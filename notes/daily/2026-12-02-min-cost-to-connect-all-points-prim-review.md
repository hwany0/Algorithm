# 2026-12-02 Min Cost to Connect All Points: 첫 풀이와 MST 정리

## 문제

LeetCode `1584. Min Cost to Connect All Points`

모든 좌표 점을 최소 비용으로 연결하고,
사용한 간선 비용의 합을 구하는 문제다.

두 점 사이의 비용은 다음 맨해튼 거리다.

```text
|x1 - x2| + |y1 - y2|
```

## 오늘 처음 풀었던 방향

처음 풀이에서는 다음과 같은 배열을 만들었다.

```java
int[][] dist = new int[size][size];
int[][] cost = new int[size][size];
```

각 점 사이의 맨해튼 거리와 간선 비용을 계산하려는 방향이었다.

```java
dist[i][j] = Math.abs(x - nx) + Math.abs(y - ny);
```

그리고 우선순위 큐를 사용했다.

```java
PriorityQueue<int[]> q =
    new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));

q.offer(new int[]{0, 0});
```

이 구조 자체가 틀린 것은 아니다.

하지만 이 문제는 두 노드 사이의 최단경로를 구하는 문제가 아니라,
모든 점을 가장 싼 비용으로 연결하는 문제다.

## 최소 신장 트리 개념

최소 신장 트리(Minimum Spanning Tree)는 다음 조건을 만족하는 트리다.

- 모든 노드를 포함한다.
- 사이클이 없다.
- 노드가 `N`개이면 간선은 정확히 `N-1`개다.
- 전체 간선 비용의 합이 최소다.

이 문제는 모든 점을 연결하는 완전 그래프의 MST 비용을 구하는 문제다.

## 첫 풀이가 잘못된 이유

첫 풀이는 다음 배열을 사용했다.

```text
dist[node][next] = 두 점 사이의 맨해튼 거리
cost[node][next] = 노드별 간선 갱신 비용
```

여기서 핵심은 `cost[node][next]`가 필요 없다는 점이다.

왜냐하면 이 문제에서는 다음 누적 최단거리를 구하지 않기 때문이다.

```text
시작점에서 next까지의 최단 누적 비용
```

대신 필요한 것은 다음 최소 간선 비용이다.

```text
현재 MST에 포함된 점들과
아직 MST에 포함되지 않은 next를 잇는 최소 비용
```

즉 필요한 배열은 다음 두 개다.

```text
visited[node]
= 해당 점이 이미 MST에 포함되었는가

minCost[node]
= 아직 미방문 점을 MST에 포함할 최소 간선 비용
```

## Prim 알고리즘 흐름

Prim 알고리즘은 다음 순서로 MST를 만든다.

1. 임의의 시작점을 선택한다.
2. 그 점을 MST에 포함한다.
3. 선택한 점과 미방문 점 사이의 거리로 `minCost`를 갱신한다.
4. `minCost`가 가장 작은 미방문 점을 선택한다.
5. 그 점을 MST에 포함한다.
6. 간선 비용을 누적한다.
7. 모든 점을 선택할 때까지 반복한다.

이 흐름은 다음과 같이 이해할 수 있다.

```text
트리에 포함된 점들
-> 아직 포함되지 않은 점들을 잇는 가장 싼 간선 선택
```

## Prim 알고리즘 코드

```java
class Solution {
    public int minCostConnectPoints(int[][] points) {
        int n = points.length;

        boolean[] visited = new boolean[n];
        int[] minCost = new int[n];

        Arrays.fill(minCost, Integer.MAX_VALUE);
        minCost[0] = 0;

        PriorityQueue<int[]> queue =
            new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));

        queue.offer(new int[]{0, 0});

        int answer = 0;

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int node = current[0];
            int cost = current[1];

            if (visited[node]) {
                continue;
            }

            visited[node] = true;
            answer += cost;

            for (int next = 0; next < n; ++next) {
                if (visited[next]) {
                    continue;
                }

                int distance =
                    Math.abs(points[node][0] - points[next][0])
                    + Math.abs(points[node][1] - points[next][1]);

                if (distance < minCost[next]) {
                    minCost[next] = distance;
                    queue.offer(new int[]{next, distance});
                }
            }
        }

        return answer;
    }
}
```

## 배열 의미

### `visited[node]`

해당 점이 이미 MST에 포함됐는지를 나타낸다.

```text
false: 아직 미방문
true: MST에 이미 포함
```

### `minCost[node]`

아직 미방문 점을 현재 MST에 포함할 때 필요한 최소 간선 비용이다.

```text
트리에 포함된 점들 중 하나에서 node를 잇는 최소 거리
```

예를 들어:

```text
minCost[3] = 12
```

이면 다음을 의미한다.

```text
이미 MST에 포함된 점들 중 하나와 점 3을 잇는 최소 비용은 12다.
```

## 첫 풀이와 Prim 풀이 비교

### 첫 풀이

```text
모든 노드 쌍의 거리 계산
cost[node][next] 갱신
가중치 최단경로처럼 큐 사용
누적 MST 비용 합산 없음
```

이 구조는 최단경로 문제와 비슷해지며,
이 문제의 정답 계산을 직접 수행하지 못한다.

### Prim 풀이

```text
하나의 시작점 선택
visited 배열로 MST 포함 여부 관리
minCost 배열로 미방문 점의 최소 간선 비용 관리
큐에서 가장 싼 점 선택
선택한 간선 비용 누적
새 점으로 미방문 점 거리 갱신
```

## 다익스트라와 Prim 비교

다익스트라:

```text
시작점에서 특정 목적지까지의 최단 누적 거리 계산
큐 원소는 누적 거리
현재 노드까지의 총 비용을 갱신
```

Prim:

```text
모든 점을 최소 비용으로 묶는 MST 계산
큐 원소는 새로운 점을 추가할 간선 비용
현재 트리 밖의 점까지의 최소 간선 비용 갱신
선택한 간선 비용을 모두 합산
```

구조는 비슷하지만 목적이 다르다.

```text
다익스트라:
시작점에서 한 노드까지 최단경로

Prim:
모든 노드를 연결하는 간선의 최소 비용 합
```

## 한 줄 핵심 정리

처음 풀이는 모든 점 쌍의 최단경로처럼 문제를 해석했지만,
1584는 다음 문제다.

```text
현재 MST에 속한 점들과
아직 속하지 않은 점 사이의 가장 작은 간선을 계속 선택해
모든 점을 연결하기
```

따라서 필요한 핵심 배열은:

```text
visited
minCost
```

이고, 우선순위 큐는 `minCost`가 작은 점부터 꺼내는 역할을 한다.
