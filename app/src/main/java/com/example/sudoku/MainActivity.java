package com.example.sudoku;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.lifecycle.ViewModelProvider;
import com.example.sudoku.model.Difficulty;
import com.example.sudoku.model.Grid;
import com.example.sudoku.model.SudokuGame;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {
    private static final String[] LANGUAGE_TAGS = {"", "en", "uk"};

    private GameViewModel viewModel;
    private BoardView board;
    private ProgressBar progress;
    private Button[] actionButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        AppLog.d("MainActivity created, restored=%b", savedInstanceState != null);

        viewModel = new ViewModelProvider(this).get(GameViewModel.class);
        board = findViewById(R.id.board);
        progress = findViewById(R.id.progress);

        Button newGame = findViewById(R.id.button_new_game);
        Button check = findViewById(R.id.button_check);
        Button hint = findViewById(R.id.button_hint);
        newGame.setOnClickListener(v -> showDifficultyDialog());
        check.setOnClickListener(v -> viewModel.check());
        hint.setOnClickListener(v -> viewModel.hint());

        Button[] keypad = buildKeypad();
        actionButtons = new Button[keypad.length + 2];
        System.arraycopy(keypad, 0, actionButtons, 0, keypad.length);
        actionButtons[keypad.length] = check;
        actionButtons[keypad.length + 1] = hint;

        board.setOnCellSelectedListener(viewModel::select);
        viewModel.getRevision().observe(this, revision -> render());
        viewModel.getLoading().observe(this, this::showLoading);
        viewModel.getEvents().observe(this, this::showEvent);
    }

    private Button[] buildKeypad() {
        GridLayout keypad = findViewById(R.id.keypad);
        Button[] buttons = new Button[Grid.SIZE + 1];
        int margin = (int) (2 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < buttons.length; i++) {
            Button button = new Button(this);
            final int digit = i + 1;
            if (i < Grid.SIZE) {
                button.setText(String.valueOf(digit));
                button.setOnClickListener(v -> viewModel.enterDigit(digit));
            } else {
                button.setText(R.string.erase);
                button.setOnClickListener(v -> viewModel.erase());
            }
            button.setMinWidth(0);
            button.setMinimumWidth(0);
            button.setPadding(0, 0, 0, 0);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            params.setMargins(margin, margin, margin, margin);
            keypad.addView(button, params);
            buttons[i] = button;
        }
        return buttons;
    }

    private void render() {
        SudokuGame game = viewModel.getGame();
        if (game == null) {
            return;
        }
        board.setState(game, viewModel.getSelected(), game.conflicts(),
                viewModel.getMarkedMistakes());
    }

    private void showLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        for (Button button : actionButtons) {
            button.setEnabled(!loading);
        }
    }

    private void showEvent(GameEvent event) {
        if (event == null || !event.markHandled()) {
            return;
        }
        String text;
        switch (event.getType()) {
            case SOLVED:
                text = getString(R.string.msg_solved);
                break;
            case NO_MISTAKES:
                text = getString(R.string.msg_no_mistakes);
                break;
            case MISTAKES_FOUND:
                text = getResources().getQuantityString(R.plurals.msg_mistakes_found,
                        event.getCount(), event.getCount());
                break;
            case SELECT_CELL_FIRST:
                text = getString(R.string.msg_select_cell);
                break;
            case CELL_IS_FIXED:
                text = getString(R.string.msg_cell_fixed);
                break;
            default:
                text = getString(R.string.msg_generation_failed);
                break;
        }
        Snackbar.make(board, text, Snackbar.LENGTH_SHORT).show();
    }

    private void showDifficultyDialog() {
        String[] names = getResources().getStringArray(R.array.difficulty_names);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.choose_difficulty)
                .setSingleChoiceItems(names, viewModel.getDifficulty().ordinal(), (dialog, which) -> {
                    dialog.dismiss();
                    viewModel.newGame(Difficulty.values()[which]);
                })
                .show();
    }

    private void showLanguageDialog() {
        String[] labels = {
                getString(R.string.language_system),
                getString(R.string.language_english),
                getString(R.string.language_ukrainian)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.choose_language)
                .setSingleChoiceItems(labels, currentLanguageIndex(), (dialog, which) -> {
                    dialog.dismiss();
                    AppLog.i("Language changed to '%s'", LANGUAGE_TAGS[which]);
                    AppCompatDelegate.setApplicationLocales(which == 0
                            ? LocaleListCompat.getEmptyLocaleList()
                            : LocaleListCompat.forLanguageTags(LANGUAGE_TAGS[which]));
                })
                .show();
    }

    private int currentLanguageIndex() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty() || locales.get(0) == null) {
            return 0;
        }
        return "uk".equals(locales.get(0).getLanguage()) ? 2 : 1;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_language) {
            showLanguageDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
