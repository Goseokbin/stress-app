# 고성능 설계 가이드 (10K-20K TPS)

이 문서는 애플리케이션이 초당 10,000~20,000 트랜잭션을 처리할 수 있도록 설계된 최적화 방안을 설명합니다.

## 1. 아키텍처 개요

### 1.1 수평 확장 전략
- **초기 복제본**: 3개 Pod
- **최대 복제본**: 20개 Pod (HPA 자동 스케일링)
- **Pod당 리소스**: 2-4 CPU, 2-4GB 메모리
- **예상 처리량**: Pod당 약 1,000-1,500 TPS

### 1.2 처리량 계산
```
목표: 10,000 ~ 20,000 TPS
Pod당 처리량: ~1,000 TPS
필요 Pod 수: 10 ~ 20개
```

## 2. JVM 최적화

### 2.1 가비지 컬렉터
- **G1GC 사용**: 대용량 힙과 낮은 지연시간에 최적화
- **MaxGCPauseMillis**: 200ms 목표
- **MaxRAMPercentage**: 75% (컨테이너 메모리 기준)

### 2.2 주요 JVM 옵션
```bash
-XX:+UseG1GC                    # G1 가비지 컬렉터
-XX:MaxGCPauseMillis=200        # GC 일시정지 목표
-XX:+UseStringDeduplication     # 문자열 중복 제거
-XX:+ParallelRefProcEnabled     # 참조 처리 병렬화
```

## 3. Spring Boot/Tomcat 최적화

### 3.1 스레드 풀 설정
- **최대 스레드**: 1,000개
- **최소 스레드**: 200개
- **최대 연결**: 10,000개
- **Accept Count**: 1,000개

### 3.2 연결 관리
- **Keep-Alive**: 활성화 (60초 타임아웃)
- **최대 Keep-Alive 요청**: 1,000개
- **연결 타임아웃**: 20초

### 3.3 압축
- **활성화**: JSON, XML, HTML, Plain Text
- **최소 크기**: 1KB

## 4. Kubernetes 설정

### 4.1 리소스 요청/제한
```yaml
requests:
  cpu: 2000m      # 2 CPU 코어
  memory: 2Gi     # 2GB 메모리
limits:
  cpu: 4000m      # 4 CPU 코어
  memory: 4Gi     # 4GB 메모리
```

### 4.2 HPA (Horizontal Pod Autoscaler)
- **최소 복제본**: 3개
- **최대 복제본**: 20개
- **스케일 업 기준**: CPU 70%, Memory 80%
- **스케일 다운**: 5분 안정화 후 50% 감소

### 4.3 Health Check
- **Readiness Probe**: 10초 초기 지연, 5초 간격
- **Liveness Probe**: 30초 초기 지연, 10초 간격

## 5. Kong API Gateway 최적화

### 5.1 권장 설정
Kong 설정 파일에 다음 옵션 추가 권장:

```yaml
# kong-config.yaml에 추가
services:
  - name: stress-service
    url: http://instana-stress:80
    connect_timeout: 10000
    write_timeout: 60000
    read_timeout: 60000
    retries: 3
```

### 5.2 연결 풀
- **최대 연결**: 1,000개
- **Keep-Alive**: 활성화

## 6. 모니터링 및 관찰성

### 6.1 필수 메트릭
- **TPS (Transactions Per Second)**
- **응답 시간 (P50, P95, P99)**
- **에러율**
- **CPU 사용률**
- **메모리 사용률**
- **GC 시간 및 빈도**
- **Active Threads**
- **Connection Pool 사용률**

### 6.2 알람 설정
- **응답 시간 P95 > 500ms**
- **에러율 > 1%**
- **CPU 사용률 > 80% (5분 이상)**
- **메모리 사용률 > 85%**

## 7. 성능 테스트

### 7.1 부하 테스트 도구
- **Apache JMeter**
- **Gatling**
- **k6**
- **wrk**

### 7.2 테스트 시나리오
1. **단계적 부하 증가**: 1K → 5K → 10K → 15K → 20K TPS
2. **지속 부하**: 20K TPS로 30분 이상 유지
3. **스파이크 테스트**: 5K → 25K 급증 테스트

### 7.3 성능 목표
- **응답 시간 P95**: < 200ms
- **응답 시간 P99**: < 500ms
- **에러율**: < 0.1%
- **가용성**: 99.9%

## 8. 추가 최적화 방안

### 8.1 비동기 처리
- CPU 집약적 작업은 비동기로 처리
- I/O 작업은 CompletableFuture 사용

### 8.2 캐싱
- 자주 조회되는 데이터는 Redis 캐싱
- 로컬 캐시 (Caffeine) 활용

### 8.3 데이터베이스 최적화 (DB 사용 시)
- 연결 풀 최적화 (HikariCP)
- 인덱스 최적화
- 쿼리 최적화
- 읽기 전용 복제본 활용

### 8.4 로깅 최적화
- 비동기 로깅 (Logback AsyncAppender)
- 로그 레벨 최적화 (WARN/ERROR만)
- 구조화된 로깅 (JSON)

## 9. 배포 체크리스트

- [ ] JVM 옵션 적용 확인
- [ ] Tomcat 스레드 풀 설정 확인
- [ ] Kubernetes 리소스 설정 확인
- [ ] HPA 설정 확인
- [ ] Health Check 설정 확인
- [ ] Kong 연결 풀 설정 확인
- [ ] 모니터링 대시보드 설정
- [ ] 알람 설정
- [ ] 부하 테스트 수행
- [ ] 성능 목표 달성 확인

## 10. 트러블슈팅

### 10.1 높은 응답 시간
- 스레드 풀 크기 증가
- GC 튜닝
- 데이터베이스 쿼리 최적화
- 네트워크 지연 확인

### 10.2 높은 에러율
- 연결 풀 크기 확인
- 메모리 부족 확인
- CPU 스로틀링 확인
- 외부 서비스 의존성 확인

### 10.3 스케일링 문제
- HPA 메트릭 확인
- 리소스 제한 확인
- 노드 리소스 확인
- 네트워크 대역폭 확인

## 11. 예상 비용

### 11.1 리소스 요구사항
- **Pod당**: 2-4 CPU, 2-4GB 메모리
- **최대 Pod 수**: 20개
- **총 리소스**: 40-80 CPU, 40-80GB 메모리

### 11.2 네트워크
- **인바운드**: 10K-20K TPS
- **아웃바운드**: 응답 크기에 따라 변동
- **대역폭**: 약 100-200 Mbps (평균 응답 10KB 기준)

