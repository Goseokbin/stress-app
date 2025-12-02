package com.skt.stress;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/stress")
public class StressController {


  private static final List<byte[]> memoryHog = new CopyOnWriteArrayList<>();


  // 고성능 처리를 위한 스레드 풀 설정
  // CPU 코어 수에 맞춰 스레드 풀 크기 조정
  private final ExecutorService cpuPool = new ThreadPoolExecutor(
      Runtime.getRuntime().availableProcessors(),
      Runtime.getRuntime().availableProcessors() * 2,
      60L, TimeUnit.SECONDS,
      new LinkedBlockingQueue<>(1000),
      new ThreadPoolExecutor.CallerRunsPolicy()
  );

  /**
   * CPU 활성화
   * 예: /stress/cpu?seconds=20&threads=4
   * - seconds: 돌릴 시간(초)
   * - threads: 동시에 바쁘게 돌릴 쓰레드 수(기본 1)
   */
  @GetMapping("/cpu")
  public ResponseEntity<String> burnCpu(
      @RequestParam(defaultValue = "10") int seconds,
      @RequestParam(defaultValue = "1") int threads) {

    if (seconds <= 0 || threads <= 0) {
      return ResponseEntity.badRequest().body("seconds>0, threads>0 이어야 합니다.");
    }

    AtomicBoolean running = new AtomicBoolean(true);
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    scheduler.schedule(() -> running.set(false), seconds, TimeUnit.SECONDS);

    List<Future<?>> futures = new ArrayList<>();
    for (int i = 0; i < threads; i++) {
      futures.add(cpuPool.submit(() -> {
        long x = 0;
        while (running.get()) {
          x += System.nanoTime() % 7;
          double y = Math.sqrt(x * 12345.6789);
          if (y == -1.0) System.out.print("");
        }
      }));
    }


    scheduler.shutdown();
    return ResponseEntity.accepted()
        .body("CPU burn started: " + threads + " threads for " + seconds + "s @ " + Instant.now());
  }

  /**
   * 메모리를 할당.
   * 예: /stress/memory?mb=1024&holdSeconds=60&chunks=8
   * - mb: 총 할당할 메모리(MB)
   * - holdSeconds: 유지할 시간(초, 0이면 계속 유지)
   * - chunks: 분할 할당 조각 수(기본 1, OOM 방지 및 GC 관찰 용이)
   */
  @GetMapping("/memory")
  public ResponseEntity<String> allocMemory(
      @RequestParam(defaultValue = "256") int mb,
      @RequestParam(defaultValue = "0") int holdSeconds,
      @RequestParam(defaultValue = "1") int chunks) {

    if (mb <= 0 || chunks <= 0) {
      return ResponseEntity.badRequest().body("mb>0, chunks>0 이어야 합니다.");
    }

    long bytesTotal = mb * 1024L * 1024L;
    long perChunk = bytesTotal / chunks;

    for (int i = 0; i < chunks; i++) {

      byte[] block = new byte[(int)Math.min(perChunk, Integer.MAX_VALUE)];
      for (int j = 0; j < block.length; j += 1024 * 1024) {
        block[j] = (byte)(j % 127);
      }
      memoryHog.add(block);
    }

    if (holdSeconds > 0) {
      ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
      scheduler.schedule(() -> {
        memoryHog.clear();
        System.gc();
        scheduler.shutdown();
      }, holdSeconds, TimeUnit.SECONDS);
    }

    return ResponseEntity.accepted()
        .body("Allocated ~" + mb + "MB across " + chunks + " chunk(s). "
            + (holdSeconds > 0 ? ("Will release after " + holdSeconds + "s.") : "Held until /memory/clear"));
  }

  @PostMapping("/memory/clear")
  public ResponseEntity<String> clearMemory() {
    int count = memoryHog.size();
    memoryHog.clear();
    System.gc();
    return ResponseEntity.ok("Cleared memory blocks: " + count);
  }


  @GetMapping("/healthz")
  public ResponseEntity<String> health() {
    return ResponseEntity.ok("OK " + Instant.now());
  }
}
