# Kong 사용 여부 비교 가이드

## Kong 없이도 20K TPS 처리 가능합니다!

Kong API Gateway는 **필수가 아닙니다**. 순수 성능 측면에서는 Kong 없이도 충분히 20K TPS를 처리할 수 있습니다.

## 아키텍처 비교

### 1. Kong 없이 직접 노출 (더 단순, 더 빠름)

```
클라이언트 → LoadBalancer/Ingress → Kubernetes Service → Pods
```

**장점:**
- ✅ **더 낮은 지연시간**: 추가 홉(hop) 없음
- ✅ **더 높은 처리량**: Kong 오버헤드 없음
- ✅ **단순한 아키텍처**: 관리 포인트 감소
- ✅ **비용 절감**: Kong 리소스 불필요

**단점:**
- ❌ API Gateway 기능 없음 (인증, 레이트 리미팅 등)
- ❌ 중앙 집중식 로깅/모니터링 어려움
- ❌ 트래픽 제어 기능 없음

### 2. Kong 사용 (더 많은 기능, 약간의 오버헤드)

```
클라이언트 → Kong → Kubernetes Service → Pods
```

**장점:**
- ✅ **인증/인가**: API Key, JWT, OAuth 등
- ✅ **레이트 리미팅**: DDoS 방어, API 할당량 관리
- ✅ **로깅/모니터링**: 중앙 집중식 로그 수집
- ✅ **플러그인**: 다양한 기능 확장
- ✅ **SSL 종료**: Kong에서 SSL 처리

**단점:**
- ❌ **추가 지연시간**: 약 1-5ms 추가
- ❌ **추가 리소스**: Kong Pod 리소스 필요
- ❌ **복잡도 증가**: 관리 포인트 증가

## 성능 비교

### Kong 없이
- **지연시간**: ~1-2ms (Pod 직접 접근)
- **처리량**: Pod 성능 그대로
- **리소스**: 애플리케이션 Pod만 필요

### Kong 사용
- **지연시간**: ~2-7ms (Kong + Pod)
- **처리량**: Kong 성능에 따라 제한 (보통 50K+ TPS 가능)
- **리소스**: Kong Pod + 애플리케이션 Pod

## 권장 사항

### Kong 없이 사용하는 경우 (권장)
- ✅ **순수 성능이 최우선**인 경우
- ✅ **단순한 API** (인증/인가 불필요)
- ✅ **내부 서비스** (보안 요구사항 낮음)
- ✅ **비용 최적화**가 중요한 경우

### Kong 사용하는 경우
- ✅ **다중 서비스** 라우팅 필요
- ✅ **인증/인가** 필수
- ✅ **레이트 리미팅** 필요
- ✅ **중앙 집중식 로깅** 필요
- ✅ **API 버전 관리** 필요

## 20K TPS 처리 시나리오

### 시나리오 1: Kong 없이 (권장)
```yaml
# stress-no-kong.yaml 사용
- LoadBalancer 또는 NGINX Ingress 사용
- 10-20개 Pod로 스케일링
- Pod당 1,000-2,000 TPS 처리
- 총 20,000-40,000 TPS 처리 가능
```

**예상 성능:**
- 응답 시간: 1-5ms (P95)
- 처리량: 20K+ TPS
- 리소스: 애플리케이션 Pod만

### 시나리오 2: Kong 사용
```yaml
# stress.yaml + kong-ingress.yaml 사용
- Kong Gateway 앞단에 배치
- Kong: 2-3개 Pod (고가용성)
- 애플리케이션: 10-20개 Pod
- Kong이 로드 밸런싱 + 라우팅
```

**예상 성능:**
- 응답 시간: 3-10ms (P95)
- 처리량: 20K+ TPS (Kong 성능에 따라)
- 리소스: Kong Pod + 애플리케이션 Pod

## 배포 방법

### Kong 없이 배포
```bash
# 옵션 1: LoadBalancer 사용
kubectl apply -f stress-no-kong.yaml

# 옵션 2: NGINX Ingress 사용 (권장)
# NGINX Ingress Controller 설치 필요
kubectl apply -f stress-no-kong.yaml
# Ingress 리소스가 자동으로 적용됨
```

### Kong 사용 배포
```bash
# Kong Ingress Controller 설치 필요
kubectl apply -f stress.yaml
kubectl apply -f kong-ingress.yaml
kubectl apply -f kong-config.yaml
```

## 결론

**20K TPS 처리를 위해서는 Kong이 필수가 아닙니다.**

- **성능 우선**: Kong 없이 직접 노출 (권장)
- **기능 우선**: Kong 사용

현재 애플리케이션은 단순한 스트레스 테스트 앱이므로, **Kong 없이 LoadBalancer나 NGINX Ingress를 사용하는 것을 권장**합니다.

## 추가 최적화 팁

### NGINX Ingress 최적화
```yaml
# Ingress 어노테이션 추가
nginx.ingress.kubernetes.io/worker-processes: "auto"
nginx.ingress.kubernetes.io/worker-connections: "16384"
nginx.ingress.kubernetes.io/upstream-keepalive-connections: "1000"
```

### LoadBalancer 최적화
- 클라우드 제공 LoadBalancer 사용 (AWS NLB, GCP NLB 등)
- Health Check 최적화
- Connection Draining 설정

