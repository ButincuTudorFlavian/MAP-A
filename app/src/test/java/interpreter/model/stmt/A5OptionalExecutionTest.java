
package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class A5OptionalExecutionTest {

    @TempDir
    Path tempDir;

    @Test
    void basicStatementsReturnEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(
                new VarDeclStmt("v", new IntType())
                        .execute(state).isEmpty()
        );

        assertTrue(
                new AssignStmt(
                        "v",
                        new ValueExp(new IntValue(10))
                ).execute(state).isEmpty()
        );

        assertTrue(
                new PrintStmt(new VarExp("v"))
                        .execute(state).isEmpty()
        );

        assertTrue(
                new NopStmt().execute(state).isEmpty()
        );

        assertEquals(
                List.of(new IntValue(10)),
                state.getOut().toList()
        );
    }

    @Test
    void controlStatementsReturnEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(
                new CompStmt(
                        new NopStmt(),
                        new NopStmt()
                ).execute(state).isEmpty()
        );

        assertTrue(
                new IfStmt(
                        new ValueExp(new BoolValue(true)),
                        new NopStmt(),
                        new NopStmt()
                ).execute(state).isEmpty()
        );

        assertTrue(
                new WhileStmt(
                        new ValueExp(new BoolValue(false)),
                        new NopStmt()
                ).execute(state).isEmpty()
        );
    }

    @Test
    void heapStatementsReturnEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(
                new VarDeclStmt(
                        "v",
                        new RefType(new IntType())
                ).execute(state).isEmpty()
        );

        assertTrue(
                new NewStmt(
                        "v",
                        new ValueExp(new IntValue(20))
                ).execute(state).isEmpty()
        );

        assertTrue(
                new WriteHeapStmt(
                        "v",
                        new ValueExp(new IntValue(30))
                ).execute(state).isEmpty()
        );

        assertEquals(
                new IntValue(30),
                state.getHeap().get(1)
        );
    }

    @Test
    void fileStatementsReturnEmpty() throws Exception {
        Path input = tempDir.resolve("input.txt");
        Files.writeString(input, "15\n");

        PrgState state = PrgState.of(new NopStmt());

        var fileExp = new ValueExp(
                new StringValue(input.toString())
        );

        new VarDeclStmt("x", new IntType()).execute(state);

        assertTrue(
                new OpenRFileStmt(fileExp)
                        .execute(state).isEmpty()
        );

        assertTrue(
                new ReadFileStmt(fileExp, "x")
                        .execute(state).isEmpty()
        );

        assertTrue(
                new CloseRFileStmt(fileExp)
                        .execute(state).isEmpty()
        );

        assertEquals(
                new IntValue(15),
                state.getSymTable().lookup("x")
        );

        assertTrue(state.getFileTable().toMap().isEmpty());
    }
}
