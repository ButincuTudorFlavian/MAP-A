package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class A5FinalExampleTest {

    @TempDir
    Path tempDir;

    @Test
    void ex14RunsBothThreads() throws Exception {

        PrgState main = PrgState.of(Examples.EX14);

        Path logFile = tempDir.resolve("ex14.log");

        Repository repo = new Repository(
                main,
                logFile.toString()
        );

        new Controller(repo, false).allStep();

        assertEquals(
                List.of(
                        new IntValue(10),
                        new IntValue(30),
                        new IntValue(32),
                        new IntValue(30)
                ),
                main.getOut().toList()
        );

        assertEquals(
                new IntValue(10),
                main.getSymTable().lookup("v")
        );

        assertEquals(
                new IntValue(30),
                main.getHeap().get(1)
        );

        List<PrgState> states = repo.getPrgList();

        assertFalse(states.isEmpty());

        PrgState child = states.stream()
                .filter(p -> p.getId() != main.getId())
                .findFirst()
                .orElseThrow();

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v")
        );

        assertSame(main.getHeap(), child.getHeap());
        assertSame(main.getOut(), child.getOut());
        assertSame(main.getFileTable(), child.getFileTable());

        assertNotSame(
                main.getSymTable(),
                child.getSymTable()
        );

        assertTrue(
                states.stream()
                        .noneMatch(PrgState::isNotCompleted)
        );

        String log = Files.readString(logFile);

        assertTrue(log.contains("Id: " + main.getId()));
        assertTrue(log.contains("Id: " + child.getId()));
        assertTrue(log.contains("fork("));
    }

    @Test
    void ex13StillThrowsException() {

        PrgState state = PrgState.of(Examples.EX13);

        Repository repo = new Repository(
                state,
                tempDir.resolve("ex13.log").toString()
        );

        Controller controller = new Controller(repo, false);

        assertThrows(
                StatementException.class,
                controller::allStep
        );
    }
}