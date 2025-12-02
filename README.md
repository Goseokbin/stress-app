# Stress Test Application

Spring Boot 기반의 시스템 리소스 스트레스 테스트 애플리케이션입니다. CPU, 메모리 리소스를 제어하여 시스템 성능 테스트 및 모니터링에 사용할 수 있습니다.

## 주요 기능

### 1. CPU 스트레스 테스트
- **엔드포인트**: `GET /stress/cpu`
- **파라미터**:
  - `seconds`: 실행 시간 (초, 기본값: 10)
  - `threads`: 동시 실행 스레드 수 (기본값: 1)
- **예시**: `/stress/cpu?seconds=20&threads=4`

### 2. 메모리 스트레스 테스트
- **엔드포인트**: `GET /stress/memory`
- **파라미터**:
  - `mb`: 할당할 메모리 크기 (MB, 기본값: 256)
  - `holdSeconds`: 메모리 유지 시간 (초, 기본값: 0 = 계속 유지)
  - `chunks`: 메모리 분할 조각 수 (기본값: 1)
- **예시**: `/stress/memory?mb=1024&holdSeconds=60&chunks=8`

### 3. 메모리 해제
- **엔드포인트**: `POST /stress/memory/clear`
- 할당된 메모리를 즉시 해제합니다.

### 4. 헬스 체크
- **엔드포인트**: `GET /stress/healthz`
- 애플리케이션 상태를 확인합니다.

## 기술 스택

- **Java**: 21
- **Spring Boot**: 3.5.6
- **빌드 도구**: Gradle
- **컨테이너**: Docker

## 빌드 및 실행

### 로컬 개발 환경

```bash
# 프로젝트 빌드
./gradlew clean build

# 애플리케이션 실행
./gradlew bootRun
```

### Docker 이미지 빌드

```bash
# Docker 이미지 빌드 (Linux 플랫폼용)
docker build --platform linux/amd64 -t stress-app:latest .

# 컨테이너 실행
docker run -d -p 8080:8080 --name stress-container stress-app:latest
```

### 쿠버네티스 배포

```bash
# 쿠버네티스 배포
kubectl apply -f stress.yaml

# 서비스 확인
kubectl get pods
kubectl get services
```

## 사용 예시

### CPU 스트레스 테스트
```bash
# 4개 스레드로 30초간 CPU 스트레스 테스트
curl "http://localhost:8080/stress/cpu?seconds=30&threads=4"
```

### 메모리 스트레스 테스트
```bash
# 512MB 메모리를 60초간 할당
curl "http://localhost:8080/stress/memory?mb=512&holdSeconds=60&chunks=4"

# 메모리 즉시 해제
curl -X POST "http://localhost:8080/stress/memory/clear"
```

### 헬스 체크
```bash
curl "http://localhost:8080/stress/healthz"
```


