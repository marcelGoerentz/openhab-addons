package org.openhab.binding.easyfamily.internal.dto.xml;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;

import com.thoughtworks.xstream.converters.ConversionException;
import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.MarshallingContext;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;

@NonNullByDefault
public class CommentConverter implements Converter {

    @Override
    @SuppressWarnings("rawtypes")
    public boolean canConvert(@Nullable Class type) {
        return Comment.class.equals(type);
    }

    @Override
    public void marshal(@Nullable Object source, HierarchicalStreamWriter writer, MarshallingContext context) {
        if (!(source instanceof Comment comment)) {
            String sourceType = source == null ? "null" : source.getClass().getName();
            throw new ConversionException("Expected a comment but received " + sourceType);
        }
        writer.addAttribute("n", comment.getN());
        writer.setValue(comment.getText());
    }

    @Override
    public @Nullable Object unmarshal(HierarchicalStreamReader reader, UnmarshallingContext context) {
        Comment comment = new Comment();
        comment.setN(reader.getAttribute("n"));
        comment.setText(reader.getValue());
        return comment;
    }
}
