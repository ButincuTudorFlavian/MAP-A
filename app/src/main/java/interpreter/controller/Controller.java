
package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IStack;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state) throws MyException {
        state.oneStep();
        return state;
    }

    public void allStep() throws MyException {

        PrgState program = repo.getPrgList().getFirst();

        repo.logPrgStateExec(program);

        if (displayFlag) {
            display(program);
        }

        while (program.isNotCompleted()) {

            program.oneStep();

            repo.logPrgStateExec(program);

            program.getHeap().setContent(
                    GarbageCollector.safeGarbageCollector(
                            GarbageCollector.getAddrFromSymTable(
                                    program.getSymTable()
                                            .toMap()
                                            .values()
                            ),
                            program.getHeap().getContent()
                    )
            );

            repo.logPrgStateExec(program);

            if (displayFlag) {
                display(program);
            }
        }
    }

    private void display(PrgState state) {

        System.out.println("--------------------------");
        System.out.println(state);
        System.out.println("--------------------------");
    }
}
