# Binary Search

## 정의
정렬된 배열(또는 한 방향으로만 변하는 범위)에서 중간 값을 기준으로 탐색 범위를 절반씩 줄여가며 찾는 알고리즘입니다.

## 핵심 조건
- 데이터가 정렬되어 있어야 한다. 답을 이분탐색할 때는 판정 결과가 단조여야 한다.
- 탐색 범위를 절반씩 줄일 수 있어야 한다.

## 불변식
- 답이 있다면 항상 `[lo, hi]` 안에 있다. 매 반복마다 답이 있을 수 없는 쪽만 버린다.

## 형태 1: 정렬된 배열에서 값 찾기

```java
int lo = 0, hi = arr.length - 1;
while (lo <= hi) {
    int mid = lo + (hi - lo) / 2;   // (lo + hi) / 2 는 오버플로 위험
    if (arr[mid] == target) return mid;
    if (arr[mid] < target) lo = mid + 1;
    else hi = mid - 1;
}
return -1;
```

## 형태 2: 답을 이분탐색 (파라메트릭 서치)

답 후보 x마다 `가능(x)`가 `✗ ✗ ✓ ✓ ✓`처럼 한 번만 바뀌면, 경계를 찾는다.

```java
// 가능한 가장 작은 x
long lo = 최소 후보, hi = 최대 후보;
while (lo < hi) {
    long mid = lo + (hi - lo) / 2;
    if (가능(mid)) hi = mid;   // mid도 답 후보
    else lo = mid + 1;
}
return lo;
```

- `✓ ✓ ✗ ✗` 모양(가능한 가장 큰 x)이면 남기고 버리는 방향이 반대가 된다.

### 스스로 물을 세 가지
1. 무엇을 x로 둘까?
2. x가 주어지면 판정이 빠른가?
3. x가 커질 때 결과가 한 방향으로만 바뀌나?

### 예시
- 책 20쪽을 7일 안에 읽으려면 하루 최소 몇 쪽? → x = 하루 쪽수, 판정 = `ceil(20 / x) <= 7`, 답 3.

## 기타 형태
- lower bound
- upper bound
- first/last occurrence
- search insert position

## 주의할 점
- `mid` 계산과 판정 중 합계가 `int`를 넘으면 `long`.
- 최소 찾기인지 최대 찾기인지에 따라 `lo`/`hi` 갱신이 달라진다.

## 시간 복잡도
- O(log n), 답 이분탐색은 O(판정 비용 × log(범위))

## 대표 문제 (프로그래머스, 쉬운 순)
- 퍼즐 게임 챌린지 (PCCP 기출, Lv2)
- 입국심사 (Lv3, lessons/43238)
- 징검다리 건너기 (Lv3, lessons/64062)
- 징검다리 (Lv4, lessons/43236)
