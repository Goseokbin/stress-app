FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/stress-0.0.1-SNAPSHOT.jar app.jar

# JVM 최적화 옵션 (10K-20K TPS 처리용)
# -XX:+UseContainerSupport: 컨테이너 메모리 제한 인식
# -XX:MaxRAMPercentage=75: 컨테이너 메모리의 75% 사용
# -XX:+UseG1GC: G1 가비지 컬렉터 사용 (대용량 힙에 최적화)
# -XX:MaxGCPauseMillis=200: GC 일시정지 목표 200ms
# -XX:+ParallelRefProcEnabled: 참조 처리 병렬화
# -XX:+UseStringDeduplication: 문자열 중복 제거
# -XX:+OptimizeStringConcat: 문자열 연결 최적화
# -Djava.security.egd=file:/dev/./urandom: 엔트로피 소스 최적화
# -XX:+ExitOnOutOfMemoryError: OOM 발생 시 즉시 종료
# -XX:+HeapDumpOnOutOfMemoryError: OOM 시 힙 덤프 생성
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75 -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+ParallelRefProcEnabled -XX:+UseStringDeduplication -XX:+OptimizeStringConcat -Djava.security.egd=file:/dev/./urandom -XX:+ExitOnOutOfMemoryError -XX:+HeapDumpOnOutOfMemoryError"

EXPOSE 80
CMD ["java","-jar","/app/app.jar"]