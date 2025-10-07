/* By Gilbert Bizimana */
package rw.dsDemo.util;
import java.util.List;
import org.apache.pdfbox.text.TextPosition;
public class positionMakerUtil implements CharSequence
{
    public positionMakerUtil(List<TextPosition> textPositions)
    {
        this(textPositions, 0, textPositions.size());
    }

    public positionMakerUtil(List<TextPosition> textPositions, int start, int end)
    {
        this.textPositions = textPositions;
        this.start = start;
        this.end = end;
    }

    public int length()
    {
        return end - start;
    }
    public char charAt(int index)
    {
        TextPosition textPosition = textPositionAt(index);
        String text = textPosition.getUnicode();
        return text.charAt(0);
    }

    public positionMakerUtil subSequence(int start, int end)
    {
        return new positionMakerUtil(textPositions, this.start + start, this.start + end);
    }

    @Override
    public String toString()
    {
        StringBuilder builder = new StringBuilder(length());
        for (int i = 0; i < length(); i++)
        {
            builder.append(charAt(i));
        }
        return builder.toString();
    }

    public TextPosition textPositionAt(int index)
    {
        return textPositions.get(start + index);
    }

    public float getX()
    {
        return textPositions.get(start).getXDirAdj() + 0;
    }

    public int getStart() {
        return start;
    }

    public float getY()
    {
        TextPosition position = textPositions.get(start);

        return position.getPageHeight() - (position.getY() + 0);
    }

    public float getWidth()
    {
        if (end == start)
            return 0;
        TextPosition first = textPositions.get(start);
        TextPosition last = textPositions.get(end - 1);
        return last.getWidthDirAdj() + last.getXDirAdj() - first.getXDirAdj();
    }

    final List<TextPosition> textPositions;
    final int start, end;
}