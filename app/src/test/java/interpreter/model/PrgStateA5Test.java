package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateA5Test {

    @Test
    void idsAreDifferent() {
        PrgState a = PrgState.of(new NopStmt());
        PrgState b = PrgState.of(new NopStmt());

        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void oneStepCompletesNop() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.isNotCompleted());
        assertTrue(state.oneStep().isEmpty());
        assertFalse(state.isNotCompleted());
    }

    @Test
    void emptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        state.oneStep();

        assertThrows(StatementException.class, state::oneStep);
    }

    @Test
    void logStartsWithId() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(
            state.toLogString().startsWith("Id: " + state.getId())
        );
    }
}