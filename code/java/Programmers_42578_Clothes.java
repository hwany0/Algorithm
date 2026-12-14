import java.util.*;

// 프로그래머스 42578 위장 (의상) - 해시 / 경우의 수
// 2026-12-14 제출 풀이 (본인 작성). 개선 포인트는 notes/daily 참고.
class Solution {
    public int solution(String[][] clothes) {
        int answer = 0;
        int m = clothes.length;
        Map<String, Integer> map = new HashMap<>();
        for (int row = 0; row < m; row++) {
            String name = clothes[row][0];
            String kind = clothes[row][1];
            int count = map.getOrDefault(kind, 0);
            map.put(kind, ++count);
        }
        int p = 1;
        for (String key : map.keySet()) {
            int count = map.getOrDefault(key, 0);
            p *= (count + 1);
        }
        return answer + p - 1;
    }
}
