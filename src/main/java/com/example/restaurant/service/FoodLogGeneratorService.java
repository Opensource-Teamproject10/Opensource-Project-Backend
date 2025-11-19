package com.example.restaurant.service;

import com.example.restaurant.entity.UserFoodLog;
import com.example.restaurant.llm.LLMClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodLogGeneratorService {

    private final LLMClient llmClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public String generateFoodLogs(int count) {

        String prompt = String.format("""
한국인의 실제 음식 선호도, 감정 패턴, 지역별 분포를 반영하여
아래 JSON 배열 형태로 %d개의 음식 소비 로그를 생성해줘.

형식:
[
  {
    "userId": 1~200,
    "mood": "행복|우울|스트레스|피곤|활기|로맨틱|편안|신남",
    "foodName": "한국 음식명",
    "foodType": "한식|양식|중식|일식|분식|패스트푸드|디저트",
    "region": "서울|경기|부산|대구|광주|대전|울산",
    "createdAt": "YYYY-MM-DD HH:mm:ss"
  }
]

조건:
- 행복: 고기류, 치킨, 바비큐 비중 증가
- 우울: 국물요리, 라멘, 분식류 증가
- 스트레스: 매운 음식·중식 매운요리 비중 증가
- 피곤: 따뜻한 국물, 죽, 해장용 음식 증가
- 활기: 단백질 위주(스테이크, 닭가슴살, 샐러드), 카페인 음료 증가
- 로맨틱: 일식, 파스타, 카페 디저트 비중 증가
- 편안: 집밥류(백반, 찌개류), 부드러운 음식 증가
- 신남: 튀김류, 분식, 패스트푸드 비중 증가
- JSON 배열만 출력, 설명 절대 금지
- createdAt은 최근 180일 이내 랜덤 생성
""", count);


        String response = llmClient.generate(prompt);

        // Ollama 응답은 {"response":"...","done":true} 형태이므로 "response"만 추출 필요
        return extractJson(response);
    }

    private String extractJson(String response) {
        try {
            return mapper.readTree(response).get("response").asText();
        } catch (Exception e) {
            throw new RuntimeException("🔥 Ollama JSON extract 실패: " + e.getMessage());
        }
    }

    public List<UserFoodLog> parseJson(String json) {
        try {
            return mapper.readValue(
                    json,
                    mapper.getTypeFactory().constructCollectionType(List.class, UserFoodLog.class)
            );
        } catch (Exception e) {
            throw new RuntimeException("🔥 LLM 생성 JSON 파싱 실패: " + e.getMessage());
        }
    }
}
