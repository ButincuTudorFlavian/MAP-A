package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state) throws MyException {
        state.oneStep();
        return state;
    }

    List<PrgState> removeCompletedPrg(List<PrgState> prgList) {
        return prgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    void oneStepForAllPrg(List<PrgState> prgList)
            throws MyException, InterruptedException {

        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
        }

        List<Callable<Optional<PrgState>>> tasks =
                prgList.stream()
                        .map(prg ->
                                (Callable<Optional<PrgState>>) prg::oneStep
                        )
                        .toList();

        List<PrgState> newPrograms = new ArrayList<>();

        List<Future<Optional<PrgState>>> futures =
                executor.invokeAll(tasks);

        for (Future<Optional<PrgState>> future : futures) {
            try {
                future.get().ifPresent(newPrograms::add);

            } catch (ExecutionException e) {
                if (e.getCause() instanceof MyException error) {
                    throw error;
                }

                throw new MyException(
                        "Unexpected error: " + e.getCause()
                );
            }
        }

        prgList.addAll(newPrograms);

        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
        }

        repo.setPrgList(prgList);
    }

    private void collectGarbage(List<PrgState> prgList) {

        if (prgList.isEmpty()) {
            return;
        }

        var values = prgList.stream()
                .flatMap(prg ->
                        prg.getSymTable()
                                .toMap()
                                .values()
                                .stream()
                )
                .toList();

        var roots = GarbageCollector.getAddrFromSymTable(values);

        IHeap heap = prgList.getFirst().getHeap();

        heap.setContent(
                GarbageCollector.safeGarbageCollector(
                        roots,
                        heap.getContent()
                )
        );
    }

    public void allStep()
            throws MyException, InterruptedException {

        executor = Executors.newFixedThreadPool(2);

        try {
            List<PrgState> prgList =
                    removeCompletedPrg(repo.getPrgList());

            while (!prgList.isEmpty()) {

                collectGarbage(prgList);

                oneStepForAllPrg(prgList);

                if (displayFlag) {
                    for (PrgState prg : prgList) {
                        display(prg);
                    }
                }

                prgList = removeCompletedPrg(
                        repo.getPrgList()
                );
            }

            List<PrgState> lastStates = repo.getPrgList();

            if (!lastStates.isEmpty()) {
                collectGarbage(lastStates);

                for (PrgState prg : lastStates) {
                    repo.logPrgStateExec(prg);
                }
            }

        } finally {
            executor.shutdownNow();
        }
    }

    private void display(PrgState state) {
        System.out.println("--------------------------");
        System.out.println(state);
        System.out.println("--------------------------");
    }
}