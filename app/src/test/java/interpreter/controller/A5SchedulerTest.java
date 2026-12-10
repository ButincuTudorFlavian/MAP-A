package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class A5SchedulerTest {

    @TempDir
    Path tempDir;

    private static IStmt sequence(IStmt... statements) {
        IStmt result = statements[statements.length - 1];

        for (int i = statements.length - 2; i >= 0; i--) {
            result = new CompStmt(statements[i], result);
        }

        return result;
    }

    @Test
    void removeCompletedPrgKeepsRunningPrograms()
            throws Exception {

        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());

        completed.oneStep();

        Repository repo = new Repository(
                running,
                tempDir.resolve("remove.log").toString()
        );

        Controller controller = new Controller(repo, false);

        List<PrgState> result = controller.removeCompletedPrg(
                new ArrayList<>(List.of(running, completed))
        );

        assertEquals(1, result.size());
        assertSame(running, result.getFirst());
    }

    @Test
    void schedulerExecutesForkExample() throws Exception {

        IStmt childBody = sequence(
                new WriteHeapStmt(
                        "a",
                        new ValueExp(new IntValue(30))
                ),
                new AssignStmt(
                        "v",
                        new ValueExp(new IntValue(32))
                ),
                new PrintStmt(new VarExp("v")),
                new PrintStmt(
                        new ReadHeapExp(new VarExp("a"))
                )
        );

        IStmt program = sequence(
                new VarDeclStmt("v", new IntType()),
                new VarDeclStmt(
                        "a",
                        new RefType(new IntType())
                ),
                new AssignStmt(
                        "v",
                        new ValueExp(new IntValue(10))
                ),
                new NewStmt(
                        "a",
                        new ValueExp(new IntValue(22))
                ),
                new ForkStmt(childBody),
                new PrintStmt(new VarExp("v")),
                new PrintStmt(
                        new ReadHeapExp(new VarExp("a"))
                )
        );

        PrgState main = PrgState.of(program);

        Path logFile = tempDir.resolve("fork.log");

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

        assertTrue(
                repo.getPrgList().stream()
                        .noneMatch(PrgState::isNotCompleted)
        );

        String log = Files.readString(logFile);

        assertTrue(log.contains("Id: " + main.getId()));
        assertTrue(log.contains("fork("));
    }

    @Test
    void garbageCollectorKeepsChildReferences()
            throws Exception {

        PrgState main = PrgState.of(new NopStmt());

        int keptAddress = main.getHeap()
                .allocate(new IntValue(20));

        int removedAddress = main.getHeap()
                .allocate(new IntValue(99));

        PrgState child = new PrgState(
                new MyStack<>(),
                main.getSymTable().copy(),
                main.getOut(),
                main.getFileTable(),
                main.getHeap(),
                new NopStmt()
        );

        child.getSymTable().put(
                "a",
                new RefValue(keptAddress, new IntType())
        );

        Repository repo = new Repository(
                main,
                tempDir.resolve("gc.log").toString()
        );

        repo.setPrgList(
                new ArrayList<>(List.of(main, child))
        );

        new Controller(repo, false).allStep();

        assertTrue(
                main.getHeap().isDefined(keptAddress)
        );

        assertFalse(
                main.getHeap().isDefined(removedAddress)
        );

        assertEquals(
                new IntValue(20),
                child.getHeap().get(keptAddress)
        );
    }

    @Test
    void schedulerPropagatesStatementErrors()
            throws Exception {

        PrgState main = PrgState.of(
                new AssignStmt(
                        "missing",
                        new ValueExp(new IntValue(5))
                )
        );

        Repository repo = new Repository(
                main,
                tempDir.resolve("error.log").toString()
        );

        Controller controller = new Controller(repo, false);

        assertThrows(
                StatementException.class,
                controller::allStep
        );
    }
}