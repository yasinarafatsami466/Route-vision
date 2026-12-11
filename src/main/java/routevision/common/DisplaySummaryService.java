package routevision.common;

import java.util.ArrayList;
import java.util.List;

/** Uses interface polymorphism to read summaries from different transport records. */
public class DisplaySummaryService {
    public List<String> collectSummaries(List<? extends Displayable> records) {
        List<String> summaries = new ArrayList<String>();
        for (Displayable record : records) summaries.add(record.getDisplaySummary());
        return summaries;
    }
}
