package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // Игра передаёт три столбца с одинаковым x; в одной горизонтали
        // y атакуемым является только ближайший к противнику живой юнит.
        Map<Integer, Unit> frontByY = new LinkedHashMap<>();
        if (unitsByRow == null) return new ArrayList<>();
        for (List<Unit> column : unitsByRow) {
            if (column == null) continue;
            for (Unit unit : column) {
                if (unit == null || !unit.isAlive()) continue;
                int y = unit.getyCoordinate();
                Unit current = frontByY.get(y);
                if (current == null || (isLeftArmyTarget
                        ? unit.getxCoordinate() > current.getxCoordinate()
                        : unit.getxCoordinate() < current.getxCoordinate())) {
                    frontByY.put(y, unit);
                }
            }
        }
        return new ArrayList<>(frontByY.values());
    }
}
