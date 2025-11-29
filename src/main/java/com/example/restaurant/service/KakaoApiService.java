package com.example.restaurant.service;

import com.example.restaurant.entity.Restaurant;
import com.example.restaurant.repository.RestaurantRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class KakaoApiService {

    private final RestaurantRepository restaurantRepository;

    @Value("${api.kakao.key}")
    private String kakaoApiKey;

    @Value("${api.naver.client-id}")
    private String naverClientId;

    @Value("${api.naver.client-secret}")
    private String naverClientSecret;

    @Value("${api.google.key}")
    private String googleApiKey;

    private static final String KAKAO_API_URL = "https://dapi.kakao.com/v2/local/search/keyword.json";
    private static final String GOOGLE_FIND_PLACE_URL = "https://maps.googleapis.com/maps/api/place/findplacefromtext/json";
    private static final String GOOGLE_PHOTO_URL = "https://maps.googleapis.com/maps/api/place/photo";
    private static final int MAX_PHOTO_WIDTH = 400; // Google Photo API 최대 너비 설정

    // =================================
    //  ⭐⭐ 즉시 호출 + DB 저장 + 결과 반환 ⭐⭐
    // =================================
    public List<Restaurant> fetchAndReturnRestaurants(String keyword) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            ObjectMapper mapper = new ObjectMapper();

            // 1) Kakao API로 맛집 목록 가져오기
            List<Restaurant> fetched = fetchFromKakao(keyword, client, mapper);

            if (fetched.isEmpty()) {
                System.out.println("⚠️ Kakao API: 검색 결과 없음 → " + keyword);
                return List.of();
            }

            // 2) 중복 제거
            Map<String, Restaurant> uniqueMap = new LinkedHashMap<>();
            for (Restaurant r : fetched) {
                uniqueMap.putIfAbsent(r.getName() + "_" + r.getAddress(), r);
            }
            List<Restaurant> unique = new ArrayList<>(uniqueMap.values());

            // 3) DB에 없는 것만 저장
            List<Restaurant> newOnes = unique.stream()
                    .filter(r -> !restaurantRepository.existsByNameAndAddress(r.getName(), r.getAddress()))
                    .toList();

            if (!newOnes.isEmpty()) {
                restaurantRepository.saveAll(newOnes);
                System.out.println("✅ 저장된 신규 맛집: " + newOnes.size());
            }

            // 4) 프론트엔드에 즉시 반환
            return unique;

        } catch (Exception e) {
            System.out.println("❌ Kakao 즉시 호출 실패: " + e.getMessage());
            return List.of();
        }
    }

    // 기존 비동기 저장 버전은 내부용
    public void fetchAndSaveRestaurants(String keyword) {
        fetchAndReturnRestaurants(keyword);
    }

    // =================================
    //           Kakao API 요청
    // =================================
    private List<Restaurant> fetchFromKakao(String query, HttpClient client, ObjectMapper mapper) {
        List<Restaurant> list = new ArrayList<>();

        try {
            String url = KAKAO_API_URL + "?query=" + URLEncoder.encode(query, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", kakaoApiKey)
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode docs = mapper.readTree(response.body()).path("documents");

            if (!docs.isArray()) return list;

            for (JsonNode node : docs) {

                String name = node.path("place_name").asText();
                String address = node.path("address_name").asText();
                String placeUrl = node.path("place_url").asText();

                Restaurant r = Restaurant.builder()
                        .name(name)
                        .category(node.path("category_name").asText())
                        .address(address)
                        .phone(node.path("phone").asText(""))
                        .x(node.path("x").asDouble())
                        .y(node.path("y").asDouble())
                        .region(query.replaceAll("\\s+", ""))
                        .placeUrl(placeUrl)
                        .imageUrl(fetchImageWithFallback(name, address)) // ⭐ 변경: Google 검색을 위해 name과 address 전달
                        .build();

                list.add(r);
            }

        } catch (Exception e) {
            System.out.println("⚠️ Kakao API 오류: " + e.getMessage());
        }

        return list;
    }

    // =================================
    //         이미지 검색 (Google 우선 → Naver 2단계 검색)
    // =================================
    private String fetchImageWithFallback(String name, String address) { // ⭐ 변경: address 인자 사용

        // 1. Google Place Photo API 시도 (최우선)
        String googleImage = fetchImageFromGoogle(name, address);
        if (googleImage != null) {
            System.out.println("✅ Google 이미지 성공: " + googleImage);
            return googleImage;
        }

        // 2. Google 실패 시, Naver 2단계 검색 시도
        String naverImage = fetchImageFromNaver(name);
        if (naverImage != null) {
            System.out.println("✅ Naver 이미지 성공: " + naverImage);
            return naverImage;
        }

        // 3. 최종 Fallback 이미지 반환
        System.out.println("⚠️ 이미지 검색 최종 실패 → Fallback 사용");
        return "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800";
    }

    /**
     * ⭐ 새로 추가: Google Place API를 이용해 Place ID를 얻고 사진 URL을 가져오는 함수
     */
    private String fetchImageFromGoogle(String name, String address) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // 1. Place ID 검색 (Find Place API 사용)
            // 이름과 주소의 일부를 포함하여 검색 쿼리 구성
            String textQuery = name + " " + address.substring(0, Math.min(address.length(), 10));
            String findPlaceUrl = GOOGLE_FIND_PLACE_URL +
                    "?input=" + URLEncoder.encode(textQuery, StandardCharsets.UTF_8) +
                    "&inputtype=textquery" +
                    "&fields=place_id,photos" + // place_id와 photos 필드 요청
                    "&key=" + googleApiKey;

            ResponseEntity<String> findPlaceResponse = restTemplate.getForEntity(findPlaceUrl, String.class);
            JsonNode findPlaceRoot = new ObjectMapper().readTree(findPlaceResponse.getBody());

            // 결과 상태 확인
            if (!findPlaceRoot.path("status").asText().equals("OK")) {
                System.out.println("⚠️ Google Find Place API 실패: " + findPlaceRoot.path("status").asText());
                return null;
            }

            JsonNode candidates = findPlaceRoot.path("candidates");
            if (!candidates.isArray() || candidates.size() == 0) return null;

            JsonNode firstCandidate = candidates.get(0);

            // 2. Photo Reference 추출
            JsonNode photos = firstCandidate.path("photos");
            if (!photos.isArray() || photos.size() == 0) return null;

            String photoReference = photos.get(0).path("photo_reference").asText();

            if (photoReference.isEmpty()) return null;

            // 3. Photo URL 생성 (Place Photo API 사용)
            String photoUrl = GOOGLE_PHOTO_URL +
                    "?maxwidth=" + MAX_PHOTO_WIDTH +
                    "&photoreference=" + photoReference +
                    "&key=" + googleApiKey;

            // Google Photo API는 URL 자체가 이미지 파일 스트림을 반환하므로, URL을 직접 반환
            return photoUrl;

        } catch (Exception e) {
            System.out.println("⚠️ Google 이미지 검색 실패: " + e.getMessage());
            return null;
        }
    }


    /**
     * ⭐ 1단계: 식당 외관/대표 이미지 검색 시도 (기존 Naver 로직 유지)
     */
    public String fetchImageFromNaver(String name) {
        try {
            // ⭐ [수정 1] 키워드를 "음식 메뉴" 대신 "식당 외관"으로 변경하여 식당 자체 사진을 우선 탐색
            String queryKeyword = name + " 식당 외관";

            String url = "https://openapi.naver.com/v1/search/image?query=" +
                    URLEncoder.encode(queryKeyword, StandardCharsets.UTF_8) +
                    "&display=10&sort=sim";

            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Naver-Client-Id", naverClientId);
            headers.set("X-Naver-Client-Secret", naverClientSecret);

            HttpEntity<Void> entity = new HttpEntity<>(headers);
            RestTemplate rest = new RestTemplate();

            ResponseEntity<String> response =
                    rest.exchange(url, HttpMethod.GET, entity, String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode items = mapper.readTree(response.getBody()).path("items");

            List<String> validImages = new ArrayList<>();

            for (JsonNode item : items) {
                String link = item.path("link").asText();

                // ✅ 확장자 / 도메인 필터링 유지
                boolean isValidExt = link.matches(".*\\.(jpg|jpeg|png|webp)$");
                boolean isSafeDomain = !(link.contains("blog")
                        || link.contains("shopping")
                        || link.contains("kin.naver.com")
                        || link.contains("ssl.pstatic.net")
                        || link.contains("news.naver.com"));

                // ⭐ [필터링 강화] 단체/행사 사진을 거르기 위한 휴리스틱
                boolean isLikelyRestaurantImage = !(link.toLowerCase().contains("졸업")
                        || link.toLowerCase().contains("행사")
                        || link.toLowerCase().contains("단체"));


                if (isValidExt && isSafeDomain && isLikelyRestaurantImage) {
                    validImages.add(link);
                }
            }

            // ⭐ [수정 2] 랜덤 선택 대신, 유사도가 가장 높은 첫 번째 이미지 반환
            if (!validImages.isEmpty()) {
                return validImages.get(0);
            }

            // ⭐ [2차 시도] "식당 외관" 검색 실패 시 "음식 메뉴"로 재시도
            return fetchImageFromNaver_Fallback(name + " 음식 메뉴");


        } catch (Exception e) {
            // Naver 1차 검색 실패 로그는 생략
        }

        return null; // 최종 실패 시 null 반환
    }

    /**
     * ⭐ 2단계: 음식 메뉴 이미지 검색 시도 (1단계 실패 시 호출)
     */
    private String fetchImageFromNaver_Fallback(String query) {
        try {
            String url = "https://openapi.naver.com/v1/search/image?query=" +
                    URLEncoder.encode(query, StandardCharsets.UTF_8) +
                    "&display=10&sort=sim";

            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Naver-Client-Id", naverClientId);
            headers.set("X-Naver-Client-Secret", naverClientSecret);

            HttpEntity<Void> entity = new HttpEntity<>(headers);
            RestTemplate rest = new RestTemplate();

            ResponseEntity<String> response =
                    rest.exchange(url, HttpMethod.GET, entity, String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode items = mapper.readTree(response.getBody()).path("items");

            List<String> validImages = new ArrayList<>();

            for (JsonNode item : items) {
                String link = item.path("link").asText();
                boolean isValidExt = link.matches(".*\\.(jpg|jpeg|png|webp)$");
                boolean isSafeDomain = !(link.contains("blog")
                        || link.contains("shopping")
                        || link.contains("kin.naver.com")
                        || link.contains("ssl.pstatic.net")
                        || link.contains("news.naver.com"));

                // 2차 시도에서는 메뉴 이미지를 찾으므로 필터링은 약하게 유지
                if (isValidExt && isSafeDomain) {
                    validImages.add(link);
                }
            }

            if (!validImages.isEmpty()) {
                return validImages.get(0); // 👈 첫 번째 이미지 반환
            }

        } catch (Exception e) {
            System.out.println("⚠️ Naver 이미지 2차 검색 실패: " + e.getMessage());
        }
        return null;
    }
}