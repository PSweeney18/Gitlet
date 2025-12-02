package gitlet.Commands;

import gitlet.versionControl.Repository;

import java.io.File;
import java.util.TreeMap;

import static gitlet.Utils.*;

public class remove {

        // Remove Constructor that removes files from staging
        public remove() {

        }

        public void removeFile(String fileName, Boolean isCommitted) {
            Repository repo = new Repository();
            Boolean isStaged = repo.getStagingArea().getFileMap().containsKey(fileName);
            TreeMap stagingMap = readObject(join(".gitlet/", "stagemap"), TreeMap.class);

            // Determine if the files are committed OR staged -- could be both, hence two ifs
            if (isCommitted) {
                removeTrackedFilesHelper(fileName);
            }
            if (isStaged) {
                removeFromStagingAreaHelper(stagingMap, fileName);
            }
        }

    /**
     * rmCommand helper method that removes files from working directory if tracked
     */
    public void removeTrackedFilesHelper(String fileName) {
        Repository repo = new Repository();
        File workingVersion = join(repo.getCwd(), fileName);
        workingVersion.deleteOnExit();
        repo.getStagingArea().addRemoveFiles(fileName);
        Commit currentCommit = readObject(join(".gitlet/objects/",
                repo.getHead().headGetter()), Commit.class);
        currentCommit.setRemoveArrayFile(fileName);
    }

    /**
     * rmCommand helper method that removes files from different version-control staging areas
     */
    public void removeFromStagingAreaHelper(TreeMap stageMap, String fileName) {
        Repository repo = new Repository();
        repo.getStagingArea().removeFiles(fileName);
        join(".gitlet/staging/", stageMap.get(fileName).toString()).deleteOnExit();
        stageMap.remove(fileName);
        writeObject(join(".gitlet/", "stagemap"), stageMap);
    }



}
