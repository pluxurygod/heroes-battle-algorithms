package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27, HEIGHT = 21;
    private static final int CELLS = WIDTH * HEIGHT;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) return new ArrayList<>();
        int sx = attackUnit.getxCoordinate(), sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate(), ty = targetUnit.getyCoordinate();
        if (!inside(sx, sy) || !inside(tx, ty)) return new ArrayList<>();
        int start = index(sx, sy), goal = index(tx, ty);
        boolean[] blocked = new boolean[CELLS];
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit == null || !unit.isAlive()) continue;
                int x = unit.getxCoordinate(), y = unit.getyCoordinate();
                if (inside(x, y)) blocked[index(x, y)] = true;
            }
        }
        blocked[start] = blocked[goal] = false;

        int[] previous = new int[CELLS];
        Arrays.fill(previous, -1);
        previous[start] = start;
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty() && previous[goal] == -1) {
            int cell = queue.removeFirst();
            int x = cell % WIDTH, y = cell / WIDTH;
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx == 0 && dy == 0) continue;
                    int nx = x + dx, ny = y + dy;
                    if (!inside(nx, ny)) continue;
                    int next = index(nx, ny);
                    if (blocked[next] || previous[next] != -1) continue;
                    previous[next] = cell;
                    queue.addLast(next);
                }
            }
        }
        List<Edge> path = new ArrayList<>();
        if (previous[goal] == -1) return path;
        for (int cell = goal; ; cell = previous[cell]) {
            path.add(new Edge(cell % WIDTH, cell / WIDTH));
            if (cell == start) break;
        }
        Collections.reverse(path);
        return path;
    }

    private static boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static int index(int x, int y) {
        return y * WIDTH + x;
    }
}
