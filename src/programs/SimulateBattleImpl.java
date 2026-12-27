package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    // Поле заполняется игровым движком через reflection.
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        LinkedHashSet<Unit> player = orderedLiving(playerArmy);
        LinkedHashSet<Unit> computer = orderedLiving(computerArmy);
        int idleRounds = 0;
        while (!player.isEmpty() && !computer.isEmpty()) {
            List<Integer> before = state(player, computer);
            LinkedHashSet<Unit> playerQueue = new LinkedHashSet<>(player);
            LinkedHashSet<Unit> computerQueue = new LinkedHashSet<>(computer);
            while ((!playerQueue.isEmpty() || !computerQueue.isEmpty())
                    && !player.isEmpty() && !computer.isEmpty()) {
                act(playerQueue, computerQueue, player, computer);
                if (player.isEmpty() || computer.isEmpty()) break;
                act(computerQueue, playerQueue, computer, player);
            }
            // Защита от патовой ситуации: несколько полных раундов подряд
            // ни один юнит не сменил позицию, здоровье или статус.
            // Один неудачный случайный выбор цели не завершает бой.
            if (before.equals(state(player, computer))) idleRounds++;
            else idleRounds = 0;
            if (idleRounds >= 3) break;
        }
    }

    private static LinkedHashSet<Unit> orderedLiving(Army army) {
        List<Unit> units = new ArrayList<>(army.getUnits());
        units.removeIf(unit -> unit == null || !unit.isAlive());
        units.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return new LinkedHashSet<>(units);
    }

    private void act(LinkedHashSet<Unit> queue, LinkedHashSet<Unit> enemyQueue,
                        LinkedHashSet<Unit> army, LinkedHashSet<Unit> enemyArmy)
            throws InterruptedException {
        Iterator<Unit> iterator = queue.iterator();
        while (iterator.hasNext()) {
            Unit unit = iterator.next();
            iterator.remove();
            if (!unit.isAlive()) {
                army.remove(unit);
                continue;
            }
            Unit target = unit.getProgram().attack();
            if (printBattleLog != null) printBattleLog.printBattleLog(unit, target);
            if (target != null && !target.isAlive()) {
                enemyQueue.remove(target);
                enemyArmy.remove(target);
            }
            if (!unit.isAlive()) army.remove(unit);
            return;
        }
    }

    private static List<Integer> state(Set<Unit> player, Set<Unit> computer) {
        List<Integer> state = new ArrayList<>();
        state.add(player.size());
        for (Set<Unit> army : List.of(player, computer)) {
            for (Unit unit : army) {
                state.add(unit.getHealth());
                state.add(unit.getxCoordinate());
                state.add(unit.getyCoordinate());
                state.add(unit.isAlive() ? 1 : 0);
            }
        }
        return state;
    }
}
