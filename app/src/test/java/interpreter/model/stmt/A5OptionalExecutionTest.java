package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class A5OptionalExecutionTest {

    @Test
    void nopReturnsEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(new NopStmt().execute(state).isEmpty());
    }

    @Test
    void declarationReturnsEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(
                new VarDeclStmt("a", new IntType())
                        .execute(state).isEmpty()
        );

        assertEquals(
                new IntValue(0),
                state.getSymTable().lookup("a")
        );
    }

    @Test
    void assignmentReturnsEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("a", new IntType()).execute(state);

        assertTrue(
                new AssignStmt(
                        "a",
                        new ValueExp(new IntValue(10))
                ).execute(state).isEmpty()
        );

        assertEquals(
                new IntValue(10),
                state.getSymTable().lookup("a")
        );
    }
}