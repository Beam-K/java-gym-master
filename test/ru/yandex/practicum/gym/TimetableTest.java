package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        List<TrainingSession> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, mondaySessions.size(), "За понедельник должно быть ровно одно занятие");
        Assertions.assertSame(singleTrainingSession, mondaySessions.get(0),
                "Вернувшееся занятие должно совпадать с добавленным");

        List<TrainingSession> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        Assertions.assertTrue(tuesdaySessions.isEmpty(), "За вторник не должно быть занятий");
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        List<TrainingSession> mondaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, mondaySessions.size());

        List<TrainingSession> thursdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        Assertions.assertEquals(2, thursdaySessions.size(), "За четверг должно быть два занятия");
        Assertions.assertEquals(new TimeOfDay(13, 0), thursdaySessions.get(0).getTimeOfDay(),
                "Первое занятие в четверг должно быть в 13:00");
        Assertions.assertEquals(new TimeOfDay(20, 0), thursdaySessions.get(1).getTimeOfDay(),
                "Второе занятие в четверг должно быть в 20:00");

        List<TrainingSession> tuesdaySessions = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        Assertions.assertTrue(tuesdaySessions.isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        List<TrainingSession> sessionsAt13 = timetable.getTrainingSessionsForDayAndTime(
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        Assertions.assertEquals(1, sessionsAt13.size());
        Assertions.assertSame(singleTrainingSession, sessionsAt13.get(0));

        List<TrainingSession> sessionsAt14 = timetable.getTrainingSessionsForDayAndTime(
                DayOfWeek.MONDAY, new TimeOfDay(14, 0));
        Assertions.assertTrue(sessionsAt14.isEmpty());
    }


    @Test
    void testGetCountByCoachesSortingDescending() {
        Timetable timetable = new Timetable();
        Coach busyCoach = new Coach("Иванов", "Иван", "Иванович");
        Coach rareCoach = new Coach("Петров", "Петр", "Петрович");
        Group group = new Group("Группа", Age.ADULT, 60);

        timetable.addNewTrainingSession(new TrainingSession(group, busyCoach, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, busyCoach, DayOfWeek.WEDNESDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, busyCoach, DayOfWeek.FRIDAY, new TimeOfDay(10, 0)));

        timetable.addNewTrainingSession(new TrainingSession(group, rareCoach, DayOfWeek.TUESDAY, new TimeOfDay(12, 0)));

        List<CounterOfTrainings> result = timetable.getCountByCoaches();

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals(busyCoach, result.get(0).getCoach(), "Первым должен идти тренер с наибольшим количеством тренировок");
        Assertions.assertEquals(3, result.get(0).getCount());
        Assertions.assertEquals(rareCoach, result.get(1).getCoach());
        Assertions.assertEquals(1, result.get(1).getCount());
    }

    @Test
    void testGetCountByCoachesEmptyTimetable() {
        Timetable timetable = new Timetable();
        List<CounterOfTrainings> result = timetable.getCountByCoaches();
        Assertions.assertTrue(result.isEmpty(), "Для пустого расписания должен вернуться пустой список");
    }

    @Test
    void testGetCountByCoachesMultipleSessionsSameTime() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Сидоров", "Сидор", "Сидорович");
        Group group1 = new Group("Группа 1", Age.CHILD, 60);
        Group group2 = new Group("Группа 2", Age.ADULT, 90);

        timetable.addNewTrainingSession(new TrainingSession(group1, coach, DayOfWeek.MONDAY, new TimeOfDay(18, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group2, coach, DayOfWeek.MONDAY, new TimeOfDay(18, 0)));

        List<CounterOfTrainings> result = timetable.getCountByCoaches();

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(coach, result.get(0).getCoach());
        Assertions.assertEquals(2, result.get(0).getCount(), "Тренер должен иметь счетчик 2, несмотря на одинаковое время");
    }

    @Test
    void testGetSessionsForDayAndTimeMultipleAtSameSlot() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Иванов", "Иван", "Иванович");
        Group group1 = new Group("Акробатика дети", Age.CHILD, 60);
        Group group2 = new Group("Акробатика взрослые", Age.ADULT, 90);
        TimeOfDay time = new TimeOfDay(18, 0);

        timetable.addNewTrainingSession(new TrainingSession(group1, coach, DayOfWeek.MONDAY, time));
        timetable.addNewTrainingSession(new TrainingSession(group2, coach, DayOfWeek.MONDAY, time));

        List<TrainingSession> sessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, time);

        Assertions.assertEquals(2, sessions.size(), "Должны вернуться обе тренировки из одного временного слота");
    }

    @Test
    void testGetSessionsForDayAndTimeIsolationBetweenDays() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Петров", "Петр", "Петрович");
        Group group = new Group("Группа", Age.ADULT, 60);
        TimeOfDay time = new TimeOfDay(10, 0);

        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.MONDAY, time));
        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.TUESDAY, time));

        List<TrainingSession> mondaySessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, time);
        Assertions.assertEquals(1, mondaySessions.size(), "За понедельник должна быть только одна тренировка");

        List<TrainingSession> tuesdaySessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.TUESDAY, time);
        Assertions.assertEquals(1, tuesdaySessions.size(), "За вторник должна быть только одна тренировка");
    }

    @Test
    void testGetSessionsForDaySortingOnRandomInsertion() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Сидоров", "Сидор", "Сидорович");
        Group group = new Group("Группа", Age.CHILD, 60);

        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.WEDNESDAY, new TimeOfDay(20, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.WEDNESDAY, new TimeOfDay(9, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.WEDNESDAY, new TimeOfDay(15, 0)));

        List<TrainingSession> sessions = timetable.getTrainingSessionsForDay(DayOfWeek.WEDNESDAY);

        Assertions.assertEquals(3, sessions.size());
        Assertions.assertEquals(new TimeOfDay(9, 0), sessions.get(0).getTimeOfDay(), "Первой должна быть тренировка в 09:00");
        Assertions.assertEquals(new TimeOfDay(15, 0), sessions.get(1).getTimeOfDay(), "Второй должна быть тренировка в 15:00");
        Assertions.assertEquals(new TimeOfDay(20, 0), sessions.get(2).getTimeOfDay(), "Третьей должна быть тренировка в 20:00");
    }
}