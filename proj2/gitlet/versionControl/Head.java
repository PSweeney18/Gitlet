package gitlet.versionControl;

import gitlet.Commands.Commit;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

import static gitlet.Utils.*;

/** Class represents the head pointer and used to get the current commit snapshot */
public class Head {

    private File HEAD;
    private File activeBranchName;

    /** Constructor for the HEAD file, which contains the HEAD commit SHA and current branchName */
    public Head() {
        this.HEAD = new File(".gitlet/head");
        this.activeBranchName = new File(".gitlet/activeBranch");
    }

    /** Reads the new Commit SHA of the current branch into a file */
    public void headSetter(String newCommit) {
        writeContents(HEAD, newCommit);
    }

    /** Reads the HEAD file which contains the SHA of the current Commit */
    public String headGetter() {
        String headSHA = readContentsAsString(HEAD);
        return headSHA;
    }

    /** Returns the name of the current branchName */
    public String getBranchName() {
        return readContentsAsString(activeBranchName);
    }

    /** Writes the name of the active branch into a save file */
    public void setBranchName(String newBranchName) {
        writeContents(activeBranchName, newBranchName);
    }

    /**
     * Helper method to the checkout branch command
     * -- Writes all the files in the present HEAD commit into the CWD
     * -- Overwrites already existing files and deletes other not present branch
     * -- Takes as input the file containing the SHA1 of the HEAD commit of the checked out branch
     */

    public void writeHeadCommitFiles(File checkoutBranch, Boolean isReset) {

        Repository repo = new Repository();
        Commit checkoutBranchHead = readObject(join(".gitlet/objects/",
                readContentsAsString(checkoutBranch)), Commit.class);
        Commit currentHead = readObject(join(".gitlet/objects/",
                repo.getHead().headGetter()), Commit.class);
        TreeMap<String, String> checkoutBranchFilesMap = checkoutBranchHead.getBlobs();

        // Overwrite files in working directory with files in checked-out branch
        for (Map.Entry<String, String> checkoutMapEntry : checkoutBranchFilesMap.entrySet()) {
            File fileToCheckout = join(repo.getCwd(), checkoutMapEntry.getKey());
            try {
                fileToCheckout.createNewFile();
                writeContents(fileToCheckout,
                        (Object) readContents(join(repo.getBlobs(),
                                checkoutBranchFilesMap.get(fileToCheckout.getName()))));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        // Delete files from working directory that are not in checked-out branch
        for (Map.Entry<String, String> currentMapEntry : currentHead.getBlobs().entrySet()) {
            if (!checkoutBranchFilesMap.containsKey(currentMapEntry.getKey())) {
                join(repo.getCwd(), currentMapEntry.getKey()).delete();
            }
        }

        // Remove files that are untracked when calling the reset command -- small corner case
        if (isReset) {
            for (String fileName : repo.getStagingArea().getFileMap().keySet()) {
                join(repo.getCwd(), fileName).delete();
            }
        }

        // Clear staging area if checked-out branch is not the current branch
        if ((!repo.getHead().headGetter().equals(checkoutBranch.getName()))) {
            repo.getStagingArea().clear();
            repo.getStagingArea().clearRemoveList();
            currentHead.clearStageDirectory();
        }

    }




}
