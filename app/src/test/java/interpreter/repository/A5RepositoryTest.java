package interpreter.repository;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class A5RepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void repositoryStartsWithOneProgram() {

        PrgState main = PrgState.of(new NopStmt());

        IRepository repo = new Repository(main);

        assertEquals(1, repo.getPrgList().size());
        assertSame(main, repo.getPrgList().getFirst());
    }

    @Test
    void getPrgListReturnsACopy() {

        PrgState main = PrgState.of(new NopStmt());
        IRepository repo = new Repository(main);

        List<PrgState> copy = repo.getPrgList();
        copy.clear();

        assertEquals(1, repo.getPrgList().size());
        assertSame(main, repo.getPrgList().getFirst());
    }

    @Test
    void setPrgListStoresMultiplePrograms() {

        PrgState main = PrgState.of(new NopStmt());
        PrgState child = PrgState.of(new NopStmt());

        IRepository repo = new Repository(main);

        List<PrgState> states = new ArrayList<>();
        states.add(main);
        states.add(child);

        repo.setPrgList(states);

        assertEquals(2, repo.getPrgList().size());
        assertSame(main, repo.getPrgList().get(0));
        assertSame(child, repo.getPrgList().get(1));
    }

    @Test
    void setPrgListMakesACopy() {

        PrgState main = PrgState.of(new NopStmt());
        PrgState child = PrgState.of(new NopStmt());

        IRepository repo = new Repository(main);

        List<PrgState> states =
                new ArrayList<>(List.of(main, child));

        repo.setPrgList(states);

        states.clear();

        assertEquals(2, repo.getPrgList().size());
    }

    @Test
    void repositoryCanStoreAnEmptyList() {

        IRepository repo = new Repository(
                PrgState.of(new NopStmt())
        );

        repo.setPrgList(List.of());

        assertTrue(repo.getPrgList().isEmpty());
    }

    @Test
    void logWritesTheGivenProgramState() throws Exception {

        PrgState main = PrgState.of(new NopStmt());
        PrgState child = PrgState.of(new NopStmt());

        Path logFile = tempDir.resolve("a5-log.txt");

        IRepository repo = new Repository(
                main,
                logFile.toString()
        );

        repo.logPrgStateExec(child);

        String log = Files.readString(logFile);

        assertTrue(
                log.contains("Id: " + child.getId() + "\n")
        );

        assertFalse(
                log.contains("Id: " + main.getId() + "\n")
        );

        assertTrue(log.contains("ExeStack:"));
        assertTrue(log.contains("SymTable:"));
        assertTrue(log.contains("Heap:"));
    }
}