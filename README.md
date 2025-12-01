도커 mysql 실행해서 데이터 확인하는법

```bash
# 1. 컨테이너 접속
docker exec -it restaurant-mysql mysql -u root -p
# 비밀번호 입력 (MYSQL_ROOT_PASSWORD) 1234

# 2. 데이터베이스 선택
USE restaurant_db;

# 3. 테이블 데이터 보기
SELECT * FROM restaurant;

# 4. 테이블 데이터 초기화
TRUNCATE TABLE restaurant;
```
수동 pull request
https://github.com/Opensource-Teamproject10/Opensource-Project-Backend/compare/feature/server...Songjaol:feature/server

api 문서화 url
http://localhost:8081/swagger-ui/index.html
