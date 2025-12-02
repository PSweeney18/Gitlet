package gitlet.Commands;


import gitlet.versionControl.Repository;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;

import static gitlet.Utils.*;

public class outputCommands {


    public void outPutCommands() {

    }

 /**
     * logCommand Method Description:
     * -- the log command displays information about each commit, prints head to initial
     * -- prints out the two heads for merge commits, as they have two parents
     * -- Example: Merge: 4975af1 2c1ead1
     */
    public void logCommand() {
        Repository repo = new Repository();
        String currentSHA = repo.getHead().headGetter();
        while (currentSHA != null) {
            Commit currentCommit = readObject(join(repo.getObjects(), currentSHA), Commit.class);
            printCommitHelper(currentCommit);
            currentSHA = currentCommit.getParentID();
        }
    }


    /** Helper method that prints out the information about each commit for log commands */
    public void printCommitHelper(Commit commitVersion) {
        System.out.println("===");
        System.out.println("commit " + commitVersion.getCommitSHA());
        if (commitVersion.getSecondCommitParent() != null) {
            System.out.println("Merge: " + commitVersion.getParentID().substring(0, 7) + " "
                    + commitVersion.getSecondCommitParent().substring(0, 7));
        }
        System.out.println("Date: " + formatDate().format(commitVersion.getDate()));
        System.out.println(commitVersion.getMessage());
        System.out.println();
    }


    /**
     * Format the time output as per the gitlet specification
     * -- Date: Wed Dec 31 16:00:00 1969 -0600
     */
    public SimpleDateFormat formatDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss yyyy Z");
        dateFormat.setTimeZone(TimeZone.getDefault());
        return dateFormat;
    }


    /**
     * globalLog Command Method Description:
     * -- similar to the log command, it prints out a long list of commits made
     * -- However, it will print out ALL commits, regardless of the branches they are in
     * -- The files are printed out regardless of the order
     */
    public void globalLogCommand() {
        // Insert null to helper method, in order to print out all commit objects
        findAndLogCommandHelper(false, null);
    }

    /**
     * findAndLogCommandHelper Description:
     * -- Prints out a list of files, either all commit objects
     * -- OR ones specified by the find method
     * -- returns boolean determining if the commit message exists or not
     */
    public Boolean findAndLogCommandHelper(Boolean isFindCall, String findMessage) {
        List<String> fileNamesList = plainFilenamesIn(join(".gitlet/", "objects"));
        boolean doesMessageExist = false;

        // Iterate and print out the commits that are specified by the input call
        for (int i = 0; i < fileNamesList.size(); i++) {
            Commit versionCommit = readObject(join(".gitlet/objects/",
                    fileNamesList.get(i)), Commit.class);

            if (isFindCall) {
                if (versionCommit.getMessage().equals(findMessage)) {
                    System.out.println(versionCommit.getCommitSHA());
                    doesMessageExist = true;
                }
            } else {
                printCommitHelper(versionCommit);
            }
        }
        return doesMessageExist;
    }

    /**
     * findCommand Method Description:
     * -- takes a commit message as input and prints out all the commits with that message
     * -- returns "Found no commit with that message", if the commit message does not exist
     */
    public void findCommand(String commitMessage) {
        //Print out the commits with the input commit message if they exist
        Boolean messageExist = findAndLogCommandHelper(true, commitMessage);

        //If the commit message does not exist, do not print out any commits, and exit
        if (!messageExist) {
            System.out.println("Found no commit with that message");
        }
    }


    /**
     * statusCommand Method Description:
     * -- prints out information regarding the current state of files in the version control
     * -- Displays existing branches, files staged for addition and removal, and extra useful info
     * -- Prints an extra blank line between different info blocks to create more aesthetic appeal
     */
    public void statusCommand() {
        List<String> branchSorted = new ArrayList<>();
        Repository repo = new Repository();
        System.out.println("=== Branches ===");
        for (File fileName : Objects.requireNonNull(repo.getBranch().listFiles())) {
            branchSorted.add(checkForMasterName(fileName.getName()));
        }
        Collections.sort(branchSorted);
        printOutListStatus(branchSorted);

        List<String> stagedFilesSorted = new ArrayList<>();
        System.out.println("=== Staged Files ===");
        stagedFilesSorted.addAll(repo.getStagingArea().getFileMap().keySet());
        Collections.sort(stagedFilesSorted);
        printOutListStatus(stagedFilesSorted);

        List<String> removedFiles = repo.getStagingArea().getRemoveFilesList();
        Collections.sort(removedFiles);
        System.out.println("=== Removed Files ===");
        printOutListStatus(removedFiles);

//        TODO: Possible avenues for future development is to print out stuff below:
//
//        System.out.println("=c== Modifications Not Staged For Commit ===");
//        getModificationsNotStaged();
//        System.out.println("UNDER --- CONSTRUCTION");

//        System.out.println("=== Untracked Files ===");
//        List<String> untrackedList = getUntrackedFiles();
//        System.out.println("UNDER --- CONSTRUCTION");
//        printOutListStatus(untrackedList);
//        System.out.println();
    }
    /**
     * Helper method that fixes issue in checking out master brach
     * -- checking out "*master" results in a logic/syntax bug when run in CLI
     */
    public String checkForMasterName(String branchName) {
        if (branchName.equals("master")) {
            branchName = "*" + branchName;
        }
        return branchName;
    }



    /**
     * Prints out all the files in the Lexicographically sorted List
     */
    public void printOutListStatus(List lexiSortedList) {
        for (Object fileName : lexiSortedList) {
            System.out.println(fileName.toString());
        }
        System.out.println();
    }

    /**
     * Helper Method Description:
     * -- Returns a list of all the files that are not tracked nor staged in the version-control
     * -- Specifically, files untracked are files in CWD, not staged, and not tracked
     * -- Includes special case where files were deleted but, then re-created
     */
    public List<String> getUntrackedFiles() {
        Repository repo = new Repository();
        File[] workingFilesList = repo.getCwd().listFiles();
        List<String> untrackedFilesList = new ArrayList<>();
        List<String> filesToIgnore = Arrays.asList(".DS_Store", ".swp", "Makefile",
                "gitlet-design.md", "local_history.patch", "pom.xml", ".gitlet", "bin",
                ".idea", "gitlet", "target", "testing", "\\");
        TreeMap<String, String> stageMap = repo.getStagingArea().getFileMap();
        TreeMap<String, String> currentMap = readObject(join(repo.getObjects(),
                repo.getHead().headGetter()), Commit.class).getBlobs();

        for (File workingFile : workingFilesList) {
            // Checks if the file is not staged, is not one of the project files
            if (!stageMap.containsKey(workingFile.getName())
                    && !currentMap.containsKey(workingFile.getName())
                    && (!filesToIgnore.contains(workingFile.getName()))) {
                String path = workingFile.getPath();
                String result = path.substring(path.lastIndexOf('/') + 1);
                untrackedFilesList.add(result);
            }
        }
        return untrackedFilesList;
    }

}










