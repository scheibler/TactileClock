package de.eric_scheibler.tactileclock.ui.dialog;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;

import android.content.Context;
import android.content.DialogInterface;

import android.os.Bundle;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;

import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.DialogFragment;

import de.eric_scheibler.tactileclock.R;


public class SelectIntegerDialog extends DialogFragment {

    public interface IntegerSelector {
        public void integerSelected(Token token, Integer newInteger);
    }

    public enum Token {
        POWER_BUTTON_LOWER_SUCCESS_BOUNDARY, POWER_BUTTON_UPPER_SUCCESS_BOUNDARY, WATCH_INTERVAL
    }

    public static final int TOKEN_POWER_BUTTON_LOWER_SUCCESS_BOUNDARY = 14101;
    public static final int TOKEN_POWER_BUTTON_UPPER_SUCCESS_BOUNDARY = 14102;
    public static final int TOKEN_WATCH_INTERVAL = 14103;

    // Store instance variables
    private IntegerSelector selector;
    private Token token;
    private int defaultValue;

    private EditText editInteger;

    public static SelectIntegerDialog newInstance(Token token, int preSelectedInteger, int defaultValue) {
        SelectIntegerDialog selectIntegerDialogInstance = new SelectIntegerDialog();
        Bundle args = new Bundle();
        args.putSerializable("token", token);
        args.putInt("preSelectedInteger", preSelectedInteger);
        args.putInt("defaultValue", defaultValue);
        selectIntegerDialogInstance.setArguments(args);
        return selectIntegerDialogInstance;
    }

    @Override public void onAttach(Context context){
        super.onAttach(context);
        if (getTargetFragment() != null
                && getTargetFragment() instanceof IntegerSelector) {
            selector = (IntegerSelector) getTargetFragment();
        } else if (context instanceof Activity
                && (Activity) context instanceof IntegerSelector) {
            selector = (IntegerSelector) context;
        }
    }

    @Override public Dialog onCreateDialog(Bundle savedInstanceState) {
        token = (Token) getArguments().getSerializable("token");
        defaultValue = getArguments().getInt("defaultValue", -1);

        String dialogTitle;
        switch (token) {
            case WATCH_INTERVAL:
                dialogTitle = getResources().getString(R.string.selectWatchIntervalDialogTitle);
                break;
            case POWER_BUTTON_LOWER_SUCCESS_BOUNDARY:
                dialogTitle = getResources().getString(R.string.selectPowerButtonLowerSuccessBoundaryDialogTitle);
                break;
            case POWER_BUTTON_UPPER_SUCCESS_BOUNDARY:
                dialogTitle = getResources().getString(R.string.selectPowerButtonUpperSuccessBoundaryDialogTitle);
                break;
            default:
                dialogTitle = "";
                break;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        // custom view
        // inflated with the dialog theme, so that the label looks like a dialog title
        final ViewGroup nullParent = null;
        LayoutInflater inflater = getActivity().getLayoutInflater().cloneInContext(builder.getContext());
        View view = inflater.inflate(R.layout.dialog_select_integer, nullParent);

        // the label replaces the dialog title
        // TalkBack reads it together with the input field, also when the field is not empty
        TextView labelInteger = (TextView) view.findViewById(R.id.labelInteger);
        labelInteger.setText(dialogTitle);

        editInteger = (EditText) view.findViewById(R.id.editInteger);
        editInteger.setText(
                String.valueOf(getArguments().getInt("preSelectedInteger", -1)));
        editInteger.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    setNewInteger();
                    return true;
                }
                return false;
            }
        });
        editInteger.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                editInteger.selectAll();
            }
        });

        AlertDialog dialog = builder
            .setView(view)
            .setPositiveButton(
                    getResources().getString(R.string.dialogOK),
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    })
            .setNegativeButton(
                    getResources().getString(R.string.dialogCancel),
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                        }
                    })
            .create();

        // show the keyboard as soon as the dialog window has focus
        editInteger.requestFocus();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        return dialog;
    }

    @Override public void onStart() {
        super.onStart();
        final AlertDialog dialog = (AlertDialog)getDialog();
        if(dialog != null) {
            dialog.setCanceledOnTouchOutside(false);
            // positive button
            Button buttonPositive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            buttonPositive.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    setNewInteger();
                }
            });
            // negative button
            Button buttonNegative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            buttonNegative.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    dismiss();
                }
            });
        }
    }

    @Override public void onDismiss(DialogInterface dialogInterface) {
        super.onDismiss(dialogInterface);
        // hide the keyboard after OK, cancel and back
        // the dialog window is already gone, so the activity window is used
        if (getActivity() != null) {
            Window window = getActivity().getWindow();
            new WindowInsetsControllerCompat(window, window.getDecorView())
                .hide(WindowInsetsCompat.Type.ime());
        }
    }

    @Override public void onStop() {
        super.onStop();
        selector = null;
    }

    private void setNewInteger() {
        Integer newInteger = null;
        try {
            newInteger = Integer.parseInt(editInteger.getText().toString());
        } catch (NumberFormatException e) {}
        if (newInteger == null || newInteger < 1) {
            Toast.makeText(
                    getActivity(),
                    getResources().getString(R.string.messageEnteredInvalidValue),
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (selector != null) {
            selector.integerSelected(token, newInteger);
        }
        dismiss();
    }

}
