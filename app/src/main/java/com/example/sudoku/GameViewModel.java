package com.example.sudoku;

import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.sudoku.model.Difficulty;
import com.example.sudoku.model.Puzzle;
import com.example.sudoku.model.SudokuGame;
import com.example.sudoku.model.SudokuGenerator;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameViewModel extends ViewModel {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private final MutableLiveData<Integer> revision = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<GameEvent> events = new MutableLiveData<>();

    private SudokuGame game;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private int selected = -1;
    private Set<Integer> markedMistakes = Collections.emptySet();
    private int generationId;

    public GameViewModel() {
        newGame(difficulty);
    }

    public LiveData<Integer> getRevision() {
        return revision;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<GameEvent> getEvents() {
        return events;
    }

    public SudokuGame getGame() {
        return game;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getSelected() {
        return selected;
    }

    public Set<Integer> getMarkedMistakes() {
        return markedMistakes;
    }

    public void newGame(Difficulty requested) {
        final int id = ++generationId;
        difficulty = requested;
        loading.setValue(true);
        AppLog.i("Generating %s puzzle", requested);
        executor.execute(() -> {
            long start = System.currentTimeMillis();
            try {
                Puzzle puzzle = SudokuGenerator.generate(requested, random);
                long elapsed = System.currentTimeMillis() - start;
                mainHandler.post(() -> applyPuzzle(id, puzzle, elapsed));
            } catch (RuntimeException error) {
                AppLog.e("Puzzle generation failed", error);
                mainHandler.post(() -> {
                    if (id == generationId) {
                        loading.setValue(false);
                        events.setValue(new GameEvent(GameEvent.Type.GENERATION_FAILED, 0));
                    }
                });
            }
        });
    }

    private void applyPuzzle(int id, Puzzle puzzle, long elapsedMs) {
        if (id != generationId) {
            AppLog.d("Discarding stale puzzle %d", id);
            return;
        }
        game = new SudokuGame(puzzle);
        selected = -1;
        markedMistakes = Collections.emptySet();
        loading.setValue(false);
        AppLog.i("Puzzle ready in %d ms", elapsedMs);
        touch();
    }

    public void select(int index) {
        selected = index;
        AppLog.d("Selected cell %d", index);
        touch();
    }

    public void enterDigit(int digit) {
        if (!canEdit()) {
            return;
        }
        if (game.setDigit(selected, digit)) {
            AppLog.d("Cell %d set to %d", selected, digit);
            afterEdit();
        }
    }

    public void erase() {
        if (!canEdit()) {
            return;
        }
        if (game.clear(selected)) {
            AppLog.d("Cell %d cleared", selected);
            afterEdit();
        }
    }

    public void hint() {
        if (!canEdit()) {
            return;
        }
        if (game.applyHint(selected)) {
            AppLog.i("Hint used for cell %d", selected);
            afterEdit();
        }
    }

    public void check() {
        if (game == null) {
            return;
        }
        Set<Integer> mistakes = game.mistakes();
        markedMistakes = mistakes;
        AppLog.i("Check: %d mistakes", mistakes.size());
        if (mistakes.isEmpty()) {
            events.setValue(new GameEvent(game.isSolved()
                    ? GameEvent.Type.SOLVED : GameEvent.Type.NO_MISTAKES, 0));
        } else {
            events.setValue(new GameEvent(GameEvent.Type.MISTAKES_FOUND, mistakes.size()));
        }
        touch();
    }

    private boolean canEdit() {
        if (game == null || Boolean.TRUE.equals(loading.getValue()) || game.isSolved()) {
            return false;
        }
        if (selected < 0) {
            events.setValue(new GameEvent(GameEvent.Type.SELECT_CELL_FIRST, 0));
            return false;
        }
        if (game.isGiven(selected)) {
            events.setValue(new GameEvent(GameEvent.Type.CELL_IS_FIXED, 0));
            return false;
        }
        return true;
    }

    private void afterEdit() {
        markedMistakes = new HashSet<>();
        if (game.isSolved()) {
            AppLog.i("Puzzle solved");
            events.setValue(new GameEvent(GameEvent.Type.SOLVED, 0));
        }
        touch();
    }

    private void touch() {
        Integer value = revision.getValue();
        revision.setValue(value == null ? 1 : value + 1);
    }

    @Override
    protected void onCleared() {
        executor.shutdownNow();
    }
}
