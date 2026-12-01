# 2026-12-01 Path With Minimum Effort 풀이 정리

## 문제

LeetCode `1631. Path With Minimum Effort`

높이 차이가 있는 격자에서 시작점부터 목적지까지 이동할 때,
경로에 포함된 가장 큰 높이 차이의 최소값을 구하는 문제다.

## 오늘 풀었던 핵심 아이디어

```text
(현재 칸, 현재까지 경로의 최대 높이 차이)
```

을 상태로 관리하고, 현재까지의 최대 높이 차이가 가장 작은 칸부터 우선 처리한다.

## 거리 배열

```java
int[][] effort = new int[n][m];

for (int i = 0; i < n; ++i) {
    Arrays.fill(effort[i], Integer.MAX_VALUE);
}

effort[0][0] = 0;
```

`effort[row][col]`의 의미는 다음과 같다.

```text
시작점에서 해당 칸까지 도달하는 경로 중
가장 작은 최대 높이 차이
```

## 우선순위 큐

```java
PriorityQueue<int[]> queue =
    new PriorityQueue<>((a, b) -> Integer.compare(a[2], b[2]));

queue.offer(new int[]{0, 0, 0});
```

큐 원소의 의미:

```text
[행, 열, 시작점부터 현재 칸까지의 최대 높이 차이]
```

비용이 작은 상태를 먼저 꺼내므로 Dijkstra 방식으로 처리할 수 있다.

## 다음 칸 비용 계산

현재 칸과 다음 칸의 높이 차이를 구한다.

```java
int edgeEffort = Math.abs(heights[row][col] - heights[nr][nc]);
```

현재 칸까지 온 경로의 최대 높이 차이와 새 간선 차이 중 더 큰 값을 다음 비용으로 사용한다.

```java
int nextEffort = Math.max(cw, edgeEffort);
```

이 문제의 경로 비용은 간선 비용의 합이 아니라,
경로에 포함된 간선 높이 차이의 최댓값이다.

예를 들어:

```text
첫 간선 차이: 100
두 번째 간선 차이: 2
```

경로 효율은 `2`가 아니라:

```text
Math.max(100, 2) = 100
```

이다.

## 거리 갱신

다음 칸까지의 비용이 기존 비용보다 작을 때만 갱신한다.

```java
if (nextEffort < effort[nr][nc]) {
    effort[nr][nc] = nextEffort;
    queue.offer(new int[]{nr, nc, nextEffort});
}
```

## 오늘 수정한 코드

```java
class Solution {
    int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public int minimumEffortPath(int[][] heights) {
        int n = heights.length;
        int m = heights[0].length;

        int[][] effort = new int[n][m];

        for (int i = 0; i < n; ++i) {
            Arrays.fill(effort[i], Integer.MAX_VALUE);
        }

        PriorityQueue<int[]> queue =
            new PriorityQueue<>((a, b) -> Integer.compare(a[2], b[2]));

        queue.offer(new int[]{0, 0, 0});
        effort[0][0] = 0;

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int row = current[0];
            int col = current[1];
            int currentEffort = current[2];

            if (currentEffort != effort[row][col]) {
                continue;
            }

            if (row == n - 1 && col == m - 1) {
                return currentEffort;
            }

            for (int[] dir : dirs) {
                int nextRow = row + dir[0];
                int nextCol = col + dir[1];

                if (nextRow < 0 || nextRow >= n
                        || nextCol < 0 || nextCol >= m) {
                    continue;
                }

                int edgeEffort = Math.abs(
                    heights[row][col] - heights[nextRow][nextCol]
                );

                int nextEffort =
                    Math.max(currentEffort, edgeEffort);

                if (nextEffort < effort[nextRow][nextCol]) {
                    effort[nextRow][nextCol] = nextEffort;
                    queue.offer(new int[]{
                        nextRow, nextCol, nextEffort
                    });
                }
            }
        }

        return 0;
    }
}
```

## 오래된 큐 항목 체크

같은 칸은 여러 번 큐에 들어갈 수 있다.
더 작은 비용으로 다시 도달하면 이전 비용을 가진 상태도 큐에 남아 있을 수 있다.

예를 들어 `(2, 2)` 칸에 다음 두 상태가 들어왔다고 가정한다.

```text
(2, 2, 100)
(2, 2, 20)
```

현재 배열의 최신 값은:

```text
effort[2][2] = 20
```

우선순위 큐는 작은 비용부터 꺼낸다.
따라서 먼저 `20` 상태가 나올 수 있다.

그 다음 이전 상태 `100`이 나오면 배열 값과 다르므로 무시한다.

```java
if (currentEffort != effort[row][col]) {
    continue;
}
```

이 검사의 의미는 다음과 같다.

```text
큐에 들어 있는 현재 비용이 배열의 최신 최소 비용과 다르면
그 큐 항목은 이전 경로의 오래된 정보다.
```

예를 들어:

```text
100 != 20 -> 오래된 항목, 무시
20 == 20 -> 최신 항목, 처리
```

## 오래된 항목을 체크하는 이유

오래된 항목을 계속 처리하면 같은 칸 주변을 불필요하게 여러 번 탐색하게 된다.

또한 큐에 중복 상태가 들어갈 수 있지만,
최신 비용과 일치하는 항목만 처리하면 이미 최적화된 경로만 이어서 확장할 수 있다.

## 목적지 조기 반환

```java
if (row == n - 1 && col == m - 1) {
    return currentEffort;
}
```

우선순위 큐가 작은 현재 효율부터 꺼내므로,
목적지를 처음 도달한 상태의 효율이 최솟값이다.

## 초기 풀이와 수정된 풀이

초기 코드는 간선 차이를 다음 칸의 거리 배열에 넣었다.

```java
int edgeEffort = Math.abs(currentHeight - nextHeight);
if (edgeEffort < effort[nextRow][nextCol]) {
    effort[nextRow][nextCol] = edgeEffort;
}
```

이 방식은 경로 전체의 최대 높이 차이를 저장하지 못한다.

정답 방향은 다음과 같다.

```java
int nextEffort = Math.max(currentEffort, edgeEffort);

if (nextEffort < effort[nextRow][nextCol]) {
    effort[nextRow][nextCol] = nextEffort;
}
```

## 핵심 정리

- 이 문제는 Dijkstra 변형이다.
- 간선 비용을 누적해서 합하지 않는다.
- 경로의 최대 간선 차이를 비용으로 사용한다.
- 다음 비용은 `Math.max(currentEffort, edgeEffort)`다.
- 우선순위 큐는 작은 현재 효율부터 꺼낸다.
- 목적지에 처음 도달한 상태가 정답이다.
- 오래된 큐 항목은 `currentEffort != effort[row][col]`로 무시한다.
