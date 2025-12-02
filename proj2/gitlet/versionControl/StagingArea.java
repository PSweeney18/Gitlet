package gitlet.versionControl;

import java.io.*;
import java.util.*;

import static gitlet.Utils.*;

public class StagingArea implements Serializable {

    /** File that holds the arrayList containing files to be staged for removal : [fileName] */
    private File fileRemoveList = new File(".gitlet/remove");
    /** The current ArrayList holding the files staged for removal */
    private ArrayList<String> removeFilesList;
    /** File containing the TreeMap which contains files staged for addition
     *  Format: <blobHash,workingblob> */
    private File fileStageFilesMap = new File(".gitlet/stagemap");
    private TreeMap<String, String> stageFilesMap; //Filename, sha1 hash of the file blob


    /** Constructor for the file staging area */
    public StagingArea() {
        this.stageFilesMap = new TreeMap<>();
        this.removeFilesList = new ArrayList<String>();
    }

    /** Returns the current staging area TreeMap containing files */
    @SuppressWarnings("unchecked")
    public TreeMap<String, String> getFileMap() {
        if (fileStageFilesMap.exists()) {
            return (TreeMap<String, String>) readObject(fileStageFilesMap, TreeMap.class);
        }
        return new TreeMap<>();
    }

    /** Updates the files in the stage treemap */
    public void addFiles(String key, String value) {
        if (fileStageFilesMap.exists() && !(isStageFileEmpty())) {
            stageFilesMap = getFileMap();
        }
        stageFilesMap.put(key, value);
        writeObject(fileStageFilesMap, stageFilesMap);
    }


    /** Method returns boolean, based on whether the stage.txt file is empty or not */
    public boolean isStageFileEmpty() {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(".gitlet/stagemap"));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        try {
            if (br.readLine().toString() == (new TreeMap<>()).toString()) {
                return true;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    /** Removes files from the stagingArea TreeMap */
    public void removeFiles(String key) {
        this.stageFilesMap.remove(key);
        writeObject(fileStageFilesMap, stageFilesMap);
    }

    /** Sets any files that have been staged for removal in the arrayList */
    public void addRemoveFiles(String fileName) {
        this.removeFilesList = getRemoveFilesList();
        removeFilesList.add(fileName);
        writeObject(fileRemoveList, removeFilesList);
    }

    /** Method to delete files from the remove area (unRemove a file by adding to staging) */
    public void deleteRemoveFiles(String fileName) {
        this.removeFilesList = getRemoveFilesList();
        removeFilesList.remove(fileName);
        writeObject(fileRemoveList, removeFilesList);
    }

    /** Method to clear the remove file directory */
    public void clearRemoveList() {
        this.removeFilesList = getRemoveFilesList();
        removeFilesList.clear();
        writeObject(fileRemoveList, removeFilesList);
    }

    /** Returns the array list containing removed commit files if there is one stored in a file */
    @SuppressWarnings("unchecked")
    public ArrayList<String> getRemoveFilesList() {
        if (fileRemoveList.exists()) {
            return readObject(fileRemoveList, ArrayList.class);
        }
        return new ArrayList<String>();
    }

    /** Clears the current Treemap and stores the empty map in the file-mapping */
    public void clear() {
        stageFilesMap = new TreeMap<>();
        writeObject(fileStageFilesMap, stageFilesMap);
    }


}
