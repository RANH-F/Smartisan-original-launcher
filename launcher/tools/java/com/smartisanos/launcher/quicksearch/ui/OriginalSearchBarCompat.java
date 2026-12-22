package com.smartisanos.launcher.quicksearch.ui;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;

/** Minimal runnable replacement for the private Smartisan SearchBar widget. */
public final class OriginalSearchBarCompat extends RelativeLayout {
    private static final String RESOURCE_PACKAGE =
            "com.smartisanos.launcher.quicksearch.originalresources";
    private EditText editText;
    private View clearButton;
    private View cancelButton;
    private OnClickListener cancelListener;
    private boolean settingsPresentation;

    public OriginalSearchBarCompat(Context context) {
        this(context, null);
    }

    public OriginalSearchBarCompat(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public OriginalSearchBarCompat(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        int layoutId = resource("layout", "qs_original_search_bar");
        if (layoutId == 0) {
            throw new IllegalStateException("qs_original_search_bar missing");
        }
        LayoutInflater.from(context).cloneInContext(context).inflate(layoutId, this, true);
        bindChildren();
    }

    public EditText getEditText() {
        return editText;
    }

    /** One settings width/height contract. The NinePatch alone owns horizontal insets. */
    public android.widget.FrameLayout createSettingsHost(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        android.widget.FrameLayout host = new android.widget.FrameLayout(context);
        host.setClipChildren(false);
        host.setClipToPadding(false);
        host.setPadding(0, Math.round(14f * density), 0, Math.round(12f * density));
        host.setLayoutParams(new android.view.ViewGroup.LayoutParams(-1, -2));
        android.widget.FrameLayout.LayoutParams params =
                new android.widget.FrameLayout.LayoutParams(-1, Math.round(52f * density));
        params.gravity = android.view.Gravity.CENTER_VERTICAL;
        host.addView(this, params);
        return host;
    }

    /** Align the field with Settings cards; retain only the in-field clear button. */
    public void setSettingsPresentation(android.graphics.drawable.Drawable background) {
        View field = findViewById(resource("id", "qs_original_search_edit_layout"));
        if (field == null) return;
        settingsPresentation = true;
        float density = getResources().getDisplayMetrics().density;
        RelativeLayout.LayoutParams fieldParams = (RelativeLayout.LayoutParams) field.getLayoutParams();
        fieldParams.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT;
        fieldParams.leftMargin = Math.round(12f * density);
        fieldParams.rightMargin = fieldParams.leftMargin;
        fieldParams.addRule(RelativeLayout.LEFT_OF, 0);
        fieldParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
        field.setLayoutParams(fieldParams);
        // Settings already supplies a rounded NinePatch with its own edge/shadow.
        // Do not stretch the QuickSearch pill or add a second system shadow.
        setBackground(background);
        field.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        cancelButton.setVisibility(GONE);
        View searchIcon = findViewById(resource("id", "qs_original_search_left_icon"));
        if (searchIcon != null) {
            RelativeLayout.LayoutParams iconParams = (RelativeLayout.LayoutParams) searchIcon.getLayoutParams();
            int iconSize = Math.round(22f * density);
            iconParams.width = iconSize;
            iconParams.height = iconSize;
            // 12dp card inset + 16dp margin + ~2dp artwork inset aligns with the 30dp Pro 3 row axis.
            iconParams.leftMargin = Math.round(16f * density);
            searchIcon.setLayoutParams(iconParams);
        }
        if (editText != null) {
            editText.setTextSize(16f);
            editText.setTextColor(0xcc000000);
            editText.setHintTextColor(0x66000000);
            if (editText.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                RelativeLayout.LayoutParams editParams =
                        (RelativeLayout.LayoutParams) editText.getLayoutParams();
                editParams.leftMargin = Math.round(12f * density);
                editText.setLayoutParams(editParams);
            }
        }
        if (clearButton != null && clearButton.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams clearParams =
                    (RelativeLayout.LayoutParams) clearButton.getLayoutParams();
            clearParams.rightMargin = Math.round(14f * density);
            clearButton.setLayoutParams(clearParams);
        }
        setClipChildren(false);
        setClipToPadding(false);
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            field.setOutlineProvider(android.view.ViewOutlineProvider.BOUNDS);
            field.setClipToOutline(false);
            field.setElevation(0f);
        }
    }

    /** Optional Pro 3 magnifying-glass override for settings-hosted search bars. */
    public void setSettingsSearchIcon(android.graphics.drawable.Drawable icon) {
        if (icon == null) return;
        View searchIcon = findViewById(resource("id", "qs_original_search_left_icon"));
        if (searchIcon != null) {
            searchIcon.setBackground(icon.mutate());
        }
    }

    public boolean usesSettingsPresentation() {
        return settingsPresentation;
    }

    public void setDarkMode(boolean dark) {
        View searchIcon = findViewById(resource("id", "qs_original_search_left_icon"));
        if (dark) {
            if (searchIcon instanceof android.widget.ImageView) {
                ((android.widget.ImageView) searchIcon).setColorFilter(
                        0xff9a9aa6, android.graphics.PorterDuff.Mode.SRC_IN);
            }
            if (searchIcon != null && searchIcon.getBackground() != null) {
                searchIcon.getBackground().mutate().setColorFilter(
                        0xff9a9aa6, android.graphics.PorterDuff.Mode.SRC_IN);
            }
            if (clearButton instanceof android.widget.ImageView) {
                ((android.widget.ImageView) clearButton).setColorFilter(
                        0xff9a9aa6, android.graphics.PorterDuff.Mode.SRC_IN);
            }
            if (clearButton != null && clearButton.getBackground() != null) {
                clearButton.getBackground().mutate().setColorFilter(
                        0xff9a9aa6, android.graphics.PorterDuff.Mode.SRC_IN);
            }
            if (editText != null) {
                editText.setTextColor(0xffe8e8ec);
                editText.setHintTextColor(0xff8a8a92);
            }
        } else {
            if (searchIcon instanceof android.widget.ImageView) {
                ((android.widget.ImageView) searchIcon).clearColorFilter();
            }
            if (searchIcon != null && searchIcon.getBackground() != null) {
                searchIcon.getBackground().clearColorFilter();
            }
            if (clearButton instanceof android.widget.ImageView) {
                ((android.widget.ImageView) clearButton).clearColorFilter();
            }
            if (clearButton != null && clearButton.getBackground() != null) {
                clearButton.getBackground().clearColorFilter();
            }
            if (editText != null && settingsPresentation) {
                editText.setTextColor(0xcc000000);
                editText.setHintTextColor(0x66000000);
            }
        }
    }

    public void setCancelListener(OnClickListener listener) {
        cancelListener = listener;
    }

    public void setInputEnabled(boolean enabled) {
        editText.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
    }

    public void setBackListener(OriginalSearchEditTextCompat.BackListener listener) {
        if (editText instanceof OriginalSearchEditTextCompat) {
            ((OriginalSearchEditTextCompat) editText).setBackListener(listener);
        }
    }

    private void bindChildren() {
        editText = (EditText) findViewById(resource("id", "qs_original_search_edit_text"));
        clearButton = findViewById(resource("id", "qs_original_search_clear"));
        cancelButton = findViewById(resource("id", "qs_original_search_cancel"));
        if (editText == null || clearButton == null || cancelButton == null) {
            throw new IllegalStateException("Original SearchBar children missing");
        }
        clearButton.setOnClickListener(new OnClickListener() {
            @Override public void onClick(View view) {
                // Pristine SearchBar.g(): clear only. The focused editor keeps focus/IME.
                editText.setText(null);
            }
        });
        cancelButton.setOnClickListener(new OnClickListener() {
            @Override public void onClick(View view) {
                if (cancelListener != null) cancelListener.onClick(view);
            }
        });
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count,
                    int after) {
            }

            @Override public void onTextChanged(CharSequence text, int start, int before,
                    int count) {
                clearButton.setVisibility(text != null && text.length() > 0
                        ? VISIBLE : GONE);
            }

            @Override public void afterTextChanged(Editable editable) {
            }
        });
    }

    private int resource(String type, String name) {
        return getResources().getIdentifier(name, type, RESOURCE_PACKAGE);
    }
}
