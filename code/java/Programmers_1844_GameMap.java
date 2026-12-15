import java.util.*;

// 프로그래머스 1844 게임 맵 최단거리 - BFS
// 2026-12-15 제출 풀이 (본인 작성, 약 24분). 개선 포인트는 notes/daily 참고.
class Solution {
    int[][] dirs = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    public int solution(int[][] maps) {
        // 최단거리를 구하기 때문에 bfs로
        int m = maps.length;
        int n = maps[0].length;
        int[][] dist = new int[m][n];
        
        // 거리배열 초기화(MAX)
        for(int i = 0; i < m; ++i) {
            Arrays.fill(dist[i], Integer.MAX_VALUE);
        }
        
        Queue<int[]> q = new ArrayDeque<>();
        q.offer(new int[]{0,0});
        dist[0][0] = 0;
        
        while(!q.isEmpty()) {
            int[] cur = q.poll();
            int r = cur[0];
            int c = cur[1];
            
            for(int[] dir : dirs) {
                int rd = cur[0] + dir[0];
                int cd = cur[1] + dir[1];
                
                // 벽이 아니고 2차원 배열 안에 있다면
                if(rd >= 0 && rd < m && cd >= 0 && cd < n && maps[rd][cd] == 1) {
                    if(dist[r][c] + 1 < dist[rd][cd]) {
                        dist[rd][cd] = dist[r][c] + 1;
                        q.offer(new int[]{rd, cd});
                    }           
                }
            }
        }
        
        return dist[m - 1][n - 1] == Integer.MAX_VALUE ? -1 : dist[m - 1][n - 1] + 1;
    }
}
