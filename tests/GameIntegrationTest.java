import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.*;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.loader.ClassLoader;
import com.battle.heroes.util.GameSpeedUtil;
import java.util.*;
import java.lang.reflect.Field;

public class GameIntegrationTest {
    public static void main(String[] args) throws Exception {
        GeneratePreset preset=ClassLoader.getGeneratePreset();
        SuitableForAttackUnitsFinder finder=ClassLoader.getSuitableForAttackUnitsFinder();
        UnitTargetPathFinder path=ClassLoader.getUnitTargetPathFinder();
        SimulateBattle simulation=ClassLoader.getSimulateBattle();
        for(Object impl:List.of(preset,finder,path,simulation)) {
            if (!impl.getClass().getName().startsWith("programs.")) throw new AssertionError(impl.getClass());
            System.out.println("LOADED: "+impl.getClass().getName());
        }
        Unit prototype=new Unit("Knight","Knight",30,5,50,"Close combat",
                new HashMap<>(),new HashMap<>(),0,0);
        Army computer=preset.generate(List.of(prototype),50);
        Unit enemy=computer.getUnits().get(0);
        Unit player=new Unit("Player","Knight",30,5,50,"Close combat",
                new HashMap<>(),new HashMap<>(),24,0);
        player.setAlive(true);
        Army ally=new Army(new ArrayList<>(List.of(player)));
        GameSpeedUtil speed=new GameSpeedUtil(0);
        player.setProgram(new UserKnightProgram(player,ally,computer,speed,finder,path));
        enemy.setProgram(new ComputerKnightProgram(enemy,computer,ally,speed,finder,path));
        Field field=simulation.getClass().getDeclaredField("printBattleLog");
        field.setAccessible(true);
        int[] logCount={0};
        field.set(simulation,(PrintBattleLog)(attacker,target)->logCount[0]++);
        simulation.simulate(ally,computer);
        if(player.isAlive()==enemy.isAlive() || logCount[0]<2) {
            throw new AssertionError("Battle did not produce exactly one survivor; actions="+logCount[0]);
        }
        System.out.println("PASS: Real game's knight programs complete battle; actions="+logCount[0]+", winner="+(player.isAlive()?"player":"computer"));
    }
}
