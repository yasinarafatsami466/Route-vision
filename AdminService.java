
package routevision.admin;

import routevision.common.AppData;
import java.util.ArrayList;
import java.util.List;

public class AdminService {

    public List<String[]> getAllFeedback() {
        synchronized (AppData.class) {
            List<String[]> copy = new ArrayList<String[]>();

            for (String[] row : AppData.feedback) {
                copy.add(row.clone());
            }

            return copy;
        }
    }

    public void deleteFeedback(int id) {
        synchronized (AppData.class) {
            for (int i = 0; i < AppData.feedback.size(); i++) {

                if (Integer.parseInt(AppData.feedback.get(i)[0]) == id) {
                    AppData.feedback.remove(i);
                    AppData.persist();
                    return;
                }
            }
        }
    }
}

