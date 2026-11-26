package de.eric_scheibler.tactileclock.ui.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.view.ViewCompat;


/**
 * TextView, which screen readers announce as heading.
 * ViewCompat also covers Android versions below 9 (API 28),
 * where the xml attribute android:accessibilityHeading is ignored.
 * The look comes from the style HeadingTextView.
 */
public class HeadingTextView extends AppCompatTextView {

    public HeadingTextView(Context context) {
        super(context);
        init();
    }

    public HeadingTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HeadingTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        ViewCompat.setAccessibilityHeading(this, true);
    }

}
