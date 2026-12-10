package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void forkCreatesChildWithIndependentSymTable()
            throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(parent);

        IStmt body = new AssignStmt(
                "v",
                new ValueExp(new IntValue(32))
        );

        PrgState child = new ForkStmt(body)
                .execute(parent)
                .orElseThrow();

        assertNotEquals(parent.getId(), child.getId());

        assertNotSame(
                parent.getExeStack(),
                child.getExeStack()
        );

        assertNotSame(
                parent.getSymTable(),
                child.getSymTable()
        );

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());

        assertEquals(
                new IntValue(0),
                child.getSymTable().lookup("v")
        );

        child.oneStep();

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v")
        );

        assertEquals(
                new IntValue(0),
                parent.getSymTable().lookup("v")
        );
    }

    @Test
    void forkDoesNotChangeParentStack()
            throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(
                new PrintStmt(new ValueExp(new IntValue(10)))
        ).execute(parent).orElseThrow();

        assertEquals(1, parent.getExeStack().toList().size());
        assertEquals(1, child.getExeStack().toList().size());

        assertTrue(parent.isNotCompleted());
        assertTrue(child.isNotCompleted());

        child.oneStep();

        assertEquals(new IntValue(10), parent.getOut().get(0));
        assertEquals(new IntValue(10), child.getOut().get(0));
    }

    @Test
    void nestedForkCreatesAnotherChild()
            throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(
                new ForkStmt(new NopStmt())
        ).execute(parent).orElseThrow();

        PrgState grandchild = child.oneStep().orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertNotEquals(parent.getId(), grandchild.getId());
        assertNotEquals(child.getId(), grandchild.getId());

        assertSame(parent.getHeap(), grandchild.getHeap());
        assertSame(parent.getOut(), grandchild.getOut());
        assertSame(parent.getFileTable(), grandchild.getFileTable());

        assertNotSame(
                child.getSymTable(),
                grandchild.getSymTable()
        );
    }
}