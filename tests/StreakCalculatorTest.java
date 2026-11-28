import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Edge cases for the streak and miss-count math. Every test passes its own
 * "today" so the results don't depend on when the tests are run.
 */
public class StreakCalculatorTest {

    private static final LocalDate MON = LocalDate.of(2026, 11, 23);
    private static final LocalDate TUE = MON.plusDays(1);
    private static final LocalDate WED = MON.plusDays(2);
    private static final LocalDate THU = MON.plusDays(3);
    private static final LocalDate FRI = MON.plusDays(4);

    private static Set<LocalDate> dates(LocalDate... days) {
        return new TreeSet<>(Set.of(days));
    }

    @Test
    void streakIsZeroWithNoCheckIns() {
        assertEquals(0, StreakCalculator.currentStreak(dates(), FRI));
    }

    @Test
    void streakCountsTodayWhenCheckedIn() {
        assertEquals(3, StreakCalculator.currentStreak(dates(WED, THU, FRI), FRI));
    }

    @Test
    void streakSurvivesUntilTodayIsOver() {
        assertEquals(2, StreakCalculator.currentStreak(dates(WED, THU), FRI));
    }

    @Test
    void streakResetsAfterAMissedDay() {
        assertEquals(1, StreakCalculator.currentStreak(dates(MON, TUE, THU), FRI));
    }

    @Test
    void streakIsZeroWhenYesterdayWasMissed() {
        assertEquals(0, StreakCalculator.currentStreak(dates(MON, TUE, WED), FRI));
    }

    @Test
    void noMissesOnTheFirstDay() {
        assertEquals(0, StreakCalculator.countMisses(dates(), MON, MON));
    }

    @Test
    void todayIsNotCountedAsAMiss() {
        assertEquals(0, StreakCalculator.countMisses(dates(MON, TUE, WED, THU), MON, FRI));
    }

    @Test
    void missesCountDaysWithoutCheckIns() {
        assertEquals(2, StreakCalculator.countMisses(dates(MON, WED), MON, FRI));
    }

    @Test
    void checkInsBeforeTheWeekAreIgnored() {
        LocalDate lastWeek = MON.minusDays(3);
        assertEquals(2, StreakCalculator.countMisses(dates(lastWeek, MON, WED), MON, FRI));
    }

    @Test
    void missesStopAtTheEndOfTheWeek() {
        LocalDate twoWeeksLater = MON.plusDays(14);
        assertEquals(6, StreakCalculator.countMisses(dates(MON), MON, twoWeeksLater));
    }

    @Test
    void longestStreakIsZeroWithNoCheckIns() {
        assertEquals(0, StreakCalculator.longestStreak(dates()));
    }

    @Test
    void longestStreakIsOneForASingleCheckIn() {
        assertEquals(1, StreakCalculator.longestStreak(dates(WED)));
    }

    @Test
    void longestStreakFindsTheBestRunAcrossGaps() {
        LocalDate lastWeek = MON.minusDays(7);
        Set<LocalDate> history = dates(lastWeek, lastWeek.plusDays(1), lastWeek.plusDays(2),
                MON, WED, THU);
        assertEquals(3, StreakCalculator.longestStreak(history));
    }

    @Test
    void longestStreakCanBeLongerThanTheCurrentOne() {
        Set<LocalDate> history = dates(MON, TUE, WED, FRI);
        assertEquals(3, StreakCalculator.longestStreak(history));
        assertEquals(1, StreakCalculator.currentStreak(history, FRI));
    }
}
