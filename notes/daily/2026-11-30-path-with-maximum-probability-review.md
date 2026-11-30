# 2026-11-30 Path with Maximum Probability 복습 정리

## 오늘 복습한 문제

LeetCode `1514. Path with Maximum Probability`

이전 풀이를 다시 보고 공부한 문제다.

핵심은 **가중치가 있는 그래프의 최단경로 패턴을 확률의 최대값으로 바꾸는 것**이다.

## 문제를 그래프로 바꾸기

간선 목록이 다음과 같을 때:

```text
[a, b, probability]
```

이를 다음 그래프 상태로 생각한다.

```text
노드: 도시 또는 정점
간선: 이동 가능한 양방향 연결
가중치: 해당 간선을 통과할 확률
목표: 시작점에서 목적지까지 곱이 최대인 경로
```

이 문제의 간선은 무방향이다.
따라서 양방향으로 모두 인접 리스트에 추가해야 한다.

```text
[a, b, probability]
-> a -> b 확률 probability
-> b -> a 확률 probability
```

## 확률 누적 방식

최단거리 문제는 누적 비용을 다음처럼 더한다.

```text
누적 비용 + 간선 비용
```

확률 문제는 누적 확률을 다음처럼 곱한다.

```text
누적 확률 × 간선 확률
```

예를 들어:

```text
start -> A = 0.5
A -> B = 0.8
```

이면:

```text
start -> A -> B = 0.5 × 0.8 = 0.4
```

## 최대 확률 배열

각 노드까지 도달한 최대 확률을 저장한다.

```java
double[] probability = new double[n];
probability[start] = 1.0;
```

나머지 노드의 초기값은 `0.0`이다.

왜냐하면 시작점에서 도달하지 못한 노드의 확률은 아직 `0`이기 때문이다.

시작점부터 시작점까지의 확률은 `1.0`이다.

## 갱신 조건

최대 확률 문제이므로 더 큰 확률이 발견되면 갱신한다.

```java
if (nextProbability > probability[next]) {
    probability[next] = nextProbability;
}
```

최단거리 문제와 비교하면:

```text
최단거리: nextCost < dist[next]
최대확률: nextProbability > probability[next]
```

방향만 반대이고, 갱신 로직 자체는 Dijkstra와 같다.

## 우선순위 큐 방향

이 문제는 최대 확률부터 먼저 처리한다.

```java
PriorityQueue<double[]> queue =
    new PriorityQueue<>((a, b) -> Double.compare(b[1], a[1]));
```

큐 원소는 다음과 같다.

```text
[현재 노드, 시작점부터 현재 노드까지 누적 확률]
```

시작점 상태는 다음과 같다.

```java
queue.offer(new double[]{start, 1.0});
```

우선순위 큐가 확률 큰 값을 먼저 꺼내므로,
목적지를 처음 꺼냈을 때 해당 경로의 확률이 최대 확률이다.

## 일반 방문 배열을 쓰면 안 되는 이유

같은 노드를 여러 번, 서로 다른 확률로 도달할 수 있다.

예를 들어:

```text
노드 C에 확률 0.4로 도달
노드 C에 확률 0.7로 다시 도달
```

이때 후자가 더 큰 확률이므로 갱신이 가능해야 한다.

따라서 일반적인 `visited`를 한 번 방문하면 다시 방문하지 않도록 사용하는 방식은 위험하다.

대신 다음 갱신 배열을 사용한다.

```java
nextProbability > probability[next]
```

## 오래된 큐 상태 처리

같은 노드가 여러 번 큐에 들어갈 수 있다.

예를 들어 이전 확률 `0.4`로 들어간 상태가 나중에 최대 확률 `0.7`로 갱신되면,
큐에는 `0.4` 상태가 남아 있을 수 있다.

따라서 다음과 같이 이전 상태를 무시한다.

```java
if (currentProbability != probability[node]) {
    continue;
}
```

## 정답 코드

```java
class Solution {
    public double maxProbability(int n, int[][] edges,
                                 double[] succProb,
                                 int start, int end) {
        Map<Integer, List<double[]>> graph = new HashMap<>();

        for (int i = 0; i < edges.length; ++i) {
            int a = edges[i][0];
            int b = edges[i][1];
            double probability = succProb[i];

            graph.computeIfAbsent(a, k -> new ArrayList<>())
                 .add(new double[]{b, probability});

            graph.computeIfAbsent(b, k -> new ArrayList<>())
                 .add(new double[]{a, probability});
        }

        double[] probability = new double[n];
        probability[start] = 1.0;

        PriorityQueue<double[]> queue =
            new PriorityQueue<>((a, b) -> Double.compare(b[1], a[1]));

        queue.offer(new double[]{start, 1.0});

        while (!queue.isEmpty()) {
            double[] current = queue.poll();
            int node = (int) current[0];
            double currentProbability = current[1];

            if (currentProbability != probability[node]) {
                continue;
            }

            if (node == end) {
                return currentProbability;
            }

            for (double[] next :
                 graph.getOrDefault(node, new ArrayList<>())) {
                int nextNode = (int) next[0];
                double edgeProbability = next[1];
                double nextProbability =
                    currentProbability * edgeProbability;

                if (nextProbability > probability[nextNode]) {
                    probability[nextNode] = nextProbability;
                    queue.offer(new double[]{nextNode, nextProbability});
                }
            }
        }

        return 0.0;
    }
}
```

## 초기 풀이와 정답 풀이의 차이

### 처음 작성한 문제점

- 확률 배열을 `1.0`으로 초기화했다.
- 우선순위 큐를 오름차순으로 설정했다.
- 최대값 갱신 대신 `<` 비교를 사용했다.
- 간선을 단방향으로만 저장했다.
- 단순 `visited`로 큰 확률 갱신을 막았다.

### 정답 풀이의 구조

- 배열 나머지 값은 `0.0`이다.
- 큐는 확률이 큰 값부터 꺼낸다.
- 더 큰 확률을 발견하면 갱신한다.
- 간선은 양방향으로 저장한다.
- 오래된 큐 상태는 확률 배열과 비교해서 무시한다.

## 복습 포인트

최대 확률 문제를 최소 거리 Dijkstra와 비교하면 다음과 같다.

```text
최단거리: 누적값을 더하고 작을 때 갱신
최대확률: 누적값을 곱하고 클 때 갱신
최단거리: 작은 누적값부터 큐에서 꺼냄
최대확률: 큰 누적값부터 큐에서 꺼냄
```

복잡도:

```text
시간 복잡도: O(E log V)
공간 복잡도: O(V + E)
```

## 오늘의 결론

이 문제는 새로운 알고리즘을 새로 외우는 문제라기보다,
이미 익힌 Dijkstra 패턴의 방향을 바꾸는 문제다.

다음 두 방향만 기억하면 된다.

```text
경로의 누적값을 곱한다.
더 큰 누적값이 발견되면 갱신한다.
```

우선순위 큐는 이 누적값이 큰 상태를 먼저 꺼낸다.

## 왜 큰 확률이면 갱신하는가

이 문제의 최종 목표는 **최대 확률**이다.

예를 들어 목적지와 같은 노드까지 다음 두 확률로 도달할 수 있다고 가정한다.

```text
기존에 찾은 확률: 0.40
새로 찾은 확률:   0.45
```

목표가 최대 확률이므로 새 확률이 기존 확률보다 크면 갱신한다.

```java
if (nextProbability > probability[nextNode]) {
    probability[nextNode] = nextProbability;
}
```

예를 들어 다음 경로가 있다고 하면:

```text
S -> A -> C = 0.5 × 0.8 = 0.40
S -> B -> C = 0.5 × 0.9 = 0.45
```

처음에 `C`의 최대 확률을 `0.40`으로 저장할 수 있다.
나중에 `0.45` 경로를 발견하면 `0.45 > 0.40`이므로 `C`의 값을 갱신한다.

반대로 새 확률이 `0.30`이라면 기존 `0.40`이 더 크므로 갱신하지 않는다.

즉 갱신 코드의 의미는 다음과 같다.

```text
현재 경로로 next에 도달한 확률이
이미 저장된 최대 확률보다 크면 갱신한다
```

최단거리와 비교하면 갱신 방향이 반대일 뿐이다.

```text
최단거리:
더 작은 누적 비용을 발견하면 갱신

최대 확률:
더 큰 누적 확률을 발견하면 갱신
```

## 왜 큰 확률을 먼저 꺼내는가

목적지에 도달하는 순간 해당 확률이 최대 확률임을 확정하기 위해서다.

우선순위 큐는 누적 확률이 큰 상태를 먼저 꺼낸다.

```java
PriorityQueue<double[]> queue =
    new PriorityQueue<>((a, b) -> Double.compare(b[1], a[1]));
```

예를 들어 목적지 후보가 다음과 같다고 하자.

```text
목적지 후보 확률: 0.40
목적지 후보 확률: 0.80
목적지 후보 확률: 0.60
```

우선순위 큐가 큰 값부터 꺼내면 처리 순서는 다음과 같다.

```text
목적지 후보 확률: 0.80
목적지 후보 확률: 0.60
목적지 후보 확률: 0.40
```

따라서 목적지 노드를 큐에서 처음 꺼냈을 때의 누적 확률이
그때까지 발견된 최대 확률이 된다.

최단거리 문제와 비교하면 구조가 같다.

```text
최단거리: 작은 누적 비용부터 처리하고 목적지 첫 도달을 최솟값으로 확정
최대 확률: 큰 누적 확률부터 처리하고 목적지 첫 도달을 최댓값으로 확정
```

목적지에서 바로 반환하는 코드는 이 우선순위 큐 구조를 전제로 한다.

```java
if (node == end) {
    return currentProbability;
}
```

확률이 양수인 간선만 사용하므로 큐에서 확률이 큰 상태부터 처리하는 것이 중요하다.

## 목적지까지 끝까지 탐색하는 방식

목적지에서 바로 반환하지 않고 큐를 끝까지 돌리는 것도 가능하다.

```java
while (!queue.isEmpty()) {
    double[] current = queue.poll();
    int node = (int) current[0];
    double currentProbability = current[1];

    if (currentProbability != probability[node]) {
        continue;
    }

    for (double[] next :
         graph.getOrDefault(node, new ArrayList<>())) {
        int nextNode = (int) next[0];
        double nextProbability =
            currentProbability * next[1];

        if (nextProbability > probability[nextNode]) {
            probability[nextNode] = nextProbability;
            queue.offer(new double[]{nextNode, nextProbability});
        }
    }
}

return probability[end];
```

두 방식의 차이는 반환 시점뿐이다.

```text
목적지에서 즉시 반환: 큰 확률부터 처리하므로 첫 목적지 도달이 정답
큐를 모두 처리: 모든 갱신이 끝난 뒤 probability[end]를 반환
```
