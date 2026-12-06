package com.github.zrdj.java.primitives.text;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class AbstractText implements Text {
    final String _value;

    AbstractText(final String value) {
        _value = value;
    }

    @Override
    public String asString() {
        return _value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        // Texts of different kinds are never equal, otherwise equals would be neither symmetric nor transitive.
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        return isEqualTo(((Text) o).asString());
    }

    @Override
    public Text findFirst(final String regex) {
        final Pattern pattern = Pattern.compile(regex);
        final Matcher matcher = pattern.matcher(orElse(""));

        return sameKind(matcher.find() ? matcher.group(0) : null);
    }

    @Override
    public abstract int hashCode();

    protected abstract boolean isEqualTo(final String other);

    protected abstract Text sameKind(final String value);
}
