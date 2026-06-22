# Java Performance Benchmark: String (+) vs StringBuilder

이 프로젝트는 자바 백엔드 개발 시 빈번하게 발생하는 문자열 연산에서 `String` 객체의 결합 연산(`+`)과 `StringBuilder.append()`의 가비지 컬렉션(GC) 유발 빈도, 메모리 점유율, 그리고 처리 속도 차이를 정밀 검증하기 위한 마이크로 벤치마크 테스트 코드입니다.

## 1. 벤치마크 개요

자바의 `String`은 **불변(Immutable)** 객체입니다. 따라서 루프문 내에서 `+` 연산자로 문자열을 계속 더하면, 매 연산마다 새로운 `String` 인스턴스가 힙(Heap) 메모리에 할당되고 기존 객체는 쓰레기(Garbage)가 되어 GC의 대상이 됩니다. 
반면, `StringBuilder`는 내부적으로 **가변적인 문자 배열(char[])**을 가지고 작동하므로 새로운 객체를 생성하지 않고 기존 메모리 공간을 확장해가며 연산합니다.

## 2. 벤치마크 결과

* **테스트 환경**: JVM (Java HotSpot(TM) 64-Bit Server VM)
* **반복 횟수**: 50,000회 (각각 `"abc"` 문자열 추가 연산 수행)

| 테스트 케이스 | 실행 시간 (Execution Time) | 대략적인 메모리 변화량 (Memory Diff) |
| :--- | :--- | :--- |
| **String (+) 결합 연산** | **362.90 ms** | **82.80 MB** |
| **StringBuilder.append()** | **6.94 ms** | **0.74 MB** |

> **분석 요약**: `StringBuilder`를 사용했을 때 실행 속도가 약 **52배 향상**되었으며, 메모리 누적 사용량은 **110배 이상 감소**했습니다. 

## 3. 테스트 코드 구조

핵심 테스트 코드는 [StringBenchmark.java](./src/com/hyeon/benchmark/StringBenchmark.java) 파일에서 확인할 수 있습니다.

### String (+) 연산 테스트
```java
String result = "";
for (int i = 0; i < ITERATIONS; i++) {
    result += APPEND_STR; // 매 루프마다 새로운 객체 생성
}
```

### StringBuilder 연산 테스트
```java
StringBuilder sb = new StringBuilder();
for (int i = 0; i < ITERATIONS; i++) {
    sb.append(APPEND_STR); // 기존 버퍼에 추가
}
String result = sb.toString();
```

## 4. 실행 방법

콘솔/터미널 환경에서 아래 명령어를 순차적으로 실행하여 직접 테스트 결과를 재현해볼 수 있습니다.

```bash
# 1. 소스코드 컴파일
javac -d bin src/com/hyeon/benchmark/StringBenchmark.java

# 2. 프로그램 실행
java -cp bin com.hyeon.benchmark.StringBenchmark
```

---

## 5. 결론 및 실무 적용점

* **대용량 파일/로그 파싱**: 대용량 CSV나 로그 파일 데이터를 파싱하여 대형 문자열 구조로 재조합할 때는 루프 내 `+` 연산을 지양하고 반드시 `StringBuilder` 또는 `StringBuffer`를 사용해야 시스템 OOM(Out of Memory)과 빈번한 Stop-the-world GC 장애를 방지할 수 있습니다.
* **단일 라인 연산**: 단일 라인 내에서의 문자열 결합(예: `String sql = "SELECT * FROM " + table + " WHERE id = " + id;`)은 컴파일러가 바이트코드 수준에서 자동으로 `StringBuilder`로 변환해주므로 편하게 `+`를 쓰셔도 무방합니다.
