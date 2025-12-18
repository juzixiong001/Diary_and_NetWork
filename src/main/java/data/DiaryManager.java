package data;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DiaryManager {
    private static final String FILE_PATH = "src\\main\\resources\\Data.txt";

    public static List<DiaryEntry> loadDiaryEntries() throws IOException, ClassNotFoundException {

        List<DiaryEntry> entries = new ArrayList<>();
        File file = new File(FILE_PATH);
        
        // 检查文件是否存在且不为空
        if (!file.exists() || file.length() == 0) {
            return entries;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                entries = (List<DiaryEntry>) obj;
            }
        }
        return entries;
    }

    public static  void saveDiaryEntries(List<DiaryEntry> entries) throws IOException {
        ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH));
        oos.writeObject(entries);
        oos.close();
    }

    public static int generateNewId(List<DiaryEntry> entries) {
        if(entries.isEmpty())
            return 1;
        int maxId = 0;
        for (DiaryEntry entry : entries) {
            if(entry.getId() > maxId)
                maxId = entry.getId();
        }
        return maxId + 1;
    }




}