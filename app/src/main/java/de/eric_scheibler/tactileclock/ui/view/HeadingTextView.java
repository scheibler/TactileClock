package de.eric_scheibler.tactileclock.ui.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.view.ViewCompat;

import de.eric_scheibler.tactileclock.R;


/**
 * TextView, which screen readers announce as heading.
 * ViewCompat also covers Android versions below 9 (API 28),
 * where the xml attribute android:accessibilityHeading is ignored.
 * The look comes from the theme attribute headingTextViewStyle (style HeadingTextView),
 * so layouts need no style attribute.
 */
public class HeadingTextView extends AppCompatTextView {

    public HeadingTextView(Context context) {
        this(context, null);
    }

    public HeadingTextView(Context context, AttributeSet attrs) {
        this(context, attrs, R.attr.headingTextViewStyle);
    }

    public HeadingTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        ViewCompat.setAccessibilityHeading(this, true);
    }

}
