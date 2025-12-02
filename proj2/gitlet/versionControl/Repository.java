package gitlet.versionControl;


import gitlet.Commands.*;
import gitlet.RemoteCommands.addRemote;
import gitlet.RemoteCommands.fetch;
import gitlet.RemoteCommands.push;
import gitlet.Utils;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import static gitlet.Utils.*;

/** Repository Class --- An implementation of a Git version control repository
 *  Creates a repository, which allows for the version control to operate
 *  The version control system provides a way to safely add, remove, and store files
 *  @Paul_Sweeney
 */
public class Repository {
    private final File cwd;
    private final File gitlet;
    private final File stage;
    private final File objects;

    private final File blobs;
    private final File branch;
    private final StagingArea stagingArea;
    private final Head head;
    private final File remoteDirectories;

    public Repository() {
        /** The current working directory.*/
        this.cwd = new File(System.getProperty("user.dir"));
        /** The .gitlet directory. */
        this.gitlet = join(this.cwd, ".gitlet");
        /** The staging area directory. */
        this.stage = join(this.gitlet, "staging");
        /** The commit objects directory. */
        this.objects = join(this.gitlet, "objects");
        /**
         * The directory holding the blobs that have been committed
         */
        this.blobs = join(this.gitlet, "blobs");
        /**
         * The directory storing the different branch fil
         */
        this.branch = join(this.gitlet, "branches");
        /**
         * The stage TreeMap representing files staged for addition
         */

        this.stagingArea = new StagingArea();
        /**
         * The File representing the current commit pointer
         */
        this.head = new Head();

        /**
         * The directory storing the different remoteDirectories files
         */
        this.remoteDirectories = join(this.gitlet, "remoteDirectories");

    }


    /**
     * initCommand Method Description:
     * -- initCommand creates a new gitlet version control System in the current directory
     * -- System will automatically create an intial commit
     * -- All repositories will share this commit
     */
    public void initCommand() {

        if (this.gitlet.isDirectory()) {
            System.out.println("A Gitlet version-control system already "
                    + "exists in the current directory.");
            return;
        }
        this.gitlet.mkdir();
        this.objects.mkdir();
        this.stage.mkdir();
        this.blobs.mkdir();
        this.branch.mkdir();
        this.remoteDirectories.mkdir();
        // Create init variable that does a majority of the work, abstracted a way
         init init = new init();
         init.makeInitialCommit();


    }

    /**
     * addCommand Method Description:
     * -- addCommand adds a copy of the file in its current form to the staging area
     * -- staging area is located in the .gitlet directory (version control system)
     * -- if the user stages an already staged file, old contents are overwritten with the new
     */

    public void addCommand(String fileName) {

        // Find the files in the work directory that are used in the addCommand
        File workingFile = join(this.cwd, fileName);
        if (!workingFile.exists()) {
            System.out.println("File does not exist.");
            return;
        }
        // Create add variable that handles a majority of the work
        add add = new add();
        add.addFile(workingFile, fileName);
    }


    /**
     * commitCommand Method Description:
     * -- the commitCommand saves a snapshot of tracked files in the staging area
     * -- each commits snapshot of files will be the same as the parent commits
     * -- files staged for addition and removal are the differences in commits
     */
    public void commitCommand(String msg) {

        // Check if the staging area is already empty
        File stageFiles = join(".gitlet/staging");
        if (stageFiles.list().length == 0 && this.stagingArea.getRemoveFilesList().size() == 0) {
            System.out.println("No changes added to the commit.");
            return;
        } else if (msg.length() == 0) {
            System.out.println("Please enter a commit message.");
            return;
        }

        // Create a new commit --- Possibly change it, so that we don't need to make a temporary commit
        Commit tmpCommit = new Commit(msg, null, null, new TreeMap<>());
        Commit newCommit = tmpCommit.createNewCommit(msg);

        // Store the commit -- (null value because this is a regular commit, not a merge commit)
        newCommit.storeCommit(newCommit, null);

        // Clear staging area of modified files
        this.stagingArea.clear();
        this.stagingArea.clearRemoveList();
        newCommit.clearStageDirectory();

    }


    /**
     * rmCommand Method Description:
     * -- the rmCommand un-stages files that are currently staged for addition.
     * -- It will remove the files from the stageMap, stage text file, and the stage TreeMap
     * -- Files that are already committed will be removed from the current working directory
     */
    public void rmCommand(String fileName) {
        File stageMapFile = new File(".gitlet/stagemap");
        Boolean isCommitted = readObject(join(this.objects,
                this.head.headGetter()), Commit.class).getBlobs().containsKey(fileName);

        if (!stageMapFile.exists() && !isCommitted) {
            System.out.println("No reason to remove the file.");
            return;
        }


        // Abstracted away remove command work
        remove rm = new remove();
        rm.removeFile(fileName, isCommitted);

    }


    /**
     * logCommand Method Description:
     * -- the log command displays information about each commit, prints head to initial
     * -- prints out the two heads for merge commits, as they have two parents
     * -- Example: Merge: 4975af1 2c1ead1
     */
    public void logCommand() {
        outputCommands basicLog = new outputCommands();
        basicLog.logCommand();
    }

    /**
     * globalLog Command Method Description:
     * -- similar to the log command, it prints out a long list of commits made
     * -- However, it will print out ALL commits, regardless of the branches they are in
     * -- The files are printed out regardless of the order
     */
    public void globalLogCommand() {
        // Insert null to helper method, in order to print out all commit objects
        outputCommands globalLog = new outputCommands();
        globalLog.globalLogCommand();
    }



    /**
     * findCommand Method Description:
     * -- takes a commit message as input and prints out all the commits with that message
     * -- returns "Found no commit with that message", if the commit message does not exist
     */
    public void findCommand(String commitMessage) {
        //Print out the commits with the input commit message if they exist
        outputCommands find = new outputCommands();
        find.findCommand(commitMessage);
    }


    /**
     * statusCommand Method Description:
     * -- prints out information regarding the current state of files in the version control
     * -- Displays existing branches, files staged for addition and removal, and extra useful info
     * -- Prints an extra blank line between different info blocks to create more aesthetic appeal
     */
    public void statusCommand() {
        outputCommands output = new outputCommands();
        output.statusCommand();
    }


    /**
     * Helper method that searches for any UIDs containing the same prefix characters
     * -- Returns the full UID filename if the UID does exist
     * -- Else, returns the original short UID if it does not exist in the objects directory
     */
    public String searchForUID(String prefix) {
        File[] files = this.objects.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().startsWith(prefix)) {
                    return file.getName();
                }
            }
        }
        return prefix;
    }


    /**
     * checkoutBranchCommand Method Description:
     * -- Takes all the files present in the current commit head and writes them into the CWD
     * -- Does not add any files not present in the new branch head
     * -- Sets the new branch as the current working branch and
     * -- Sets the HEAD as the new branches commit HEAD
     */
    public void checkoutBranchCommand(String branchName) {
        checkout check = new checkout();
        check.checkoutBranch(branchName);
    }



    /**
     * branchCommand Method Description:
     * -- Creates a new branch using the given name, and stores it inside of the branches directory
     * -- Branch stores the SHA-1 identifier of the current HEAD commit head
     * -- Command does not immediately switch to the newly created branch (requires a checkout)
     */
    public void branchCommand(String newBranchName) {
        File branchFile = join(".gitlet/branches/", newBranchName);
        if (branchFile.exists()) {
            System.out.println("A branch with that name already exists.");
            return;
        }
        String commitSHA = this.head.headGetter();
        writeContents(join(this.gitlet, "branches/" + newBranchName), commitSHA);
    }

    /**
     * rmBranchCommand method Description:
     * -- Deletes the branch with the given name from the branches directory
     * -- Only deletes the pointer (file storing SHA-1 hash of the commit being pointed at)
     * -- DOES NOT delete any commit files
     */
    public void rmBranchCommand(String branchName) {
        File branchFile = join(".gitlet/branches/", branchName);
        if (!branchFile.exists()) {
            System.out.println("A branch with that name does not exist.");
            return;
        } else if (readContentsAsString(new File(".gitlet/activeBranch")).equals(branchName)) {
            System.out.println("Cannot remove the current branch.");
            return;
        }
        branchFile.delete();
    }
    /**
     * checkoutCommitFileCommand Method Description:
     * -- Takes the version of the working directory file, and rewrites using the desired commit
     * -- Change the Head commit to be the specified commit ID by the user to allow for code re-use
     * -- By changing the head commit, this allows for the call to `checkout`File Command
     * -- Allows for short UID search by calling the searchForUID method
     */
    public void checkoutCommitFileCommand(String commitID, String fileName) {

        Repository repo = new Repository();
        // Update commitID to full ID if it is a short UID
        commitID = repo.commitUIDHelper(commitID);

        // Update the currentHead to the desired commitID input to call the checkoutFileCommand
        String currentHeadSHA = repo.getHead().headGetter();
        repo.getHead().headSetter(commitID);
        checkoutFileCommand(fileName);
        repo.getHead().headSetter(currentHeadSHA);
    }



    /**
     * checkoutFileCommand Method Description:
     * -- updates the working directory file specified as input (fileName)
     * -- writes the contents of the current snapshot version into the working directory version
     * -- if the file specified does not exist, do not update any files and exit
     */
    public void checkoutFileCommand(String fileName) {
        checkout car = new checkout();
        car.checkOutFile(fileName);

    }
    /**
     * UID Commit search up helper method that
     */
    public String commitUIDHelper(String commitID) {
        if (commitID.length() < 40) {
            commitID = searchForUID(commitID);
        }

        File previousCommitVersion = join(".gitlet/objects/", commitID);
        if (!previousCommitVersion.exists()) {
            System.out.println("No commit with that id exists.");
            System.exit(0);
        }
        return commitID;
    }

    /**
     * resetCommand method Description:
     * -- Checks out all files tracked by the given commit
     * -- Removes tracked files not present in the commit being reset
     * -- Moves current branch's head to the parameter commitID
     * -- Allows for short UID resets (i.e. reset 5f53b2f8)
     */
    public void resetCommand(String commitID) {

        commitID = commitUIDHelper(commitID);
        outputCommands output = new outputCommands();
        if (output.getUntrackedFiles().size() > 0) {
            System.out.println("There is an untracked file in the way; "
                    + "delete it, or add and commit it first.");
            return;
        }
        writeContents(join(this.branch, this.head.getBranchName()), commitID);
        this.head.writeHeadCommitFiles(join(this.branch, this.head.getBranchName()), true);
        this.head.headSetter(commitID);
        writeObject(join(".gitlet/", "EntireCommitMap"),
                readObject(join(".gitlet/objects/",
                        this.head.headGetter()), Commit.class).getBlobs());
    }

    /** mergeCommand method Description:
     * -- the merge command merges files from the given branch into the current branch
     * -- Creates a new commit a with two parent heads, the current head and the other branch
     * -- Uses the BFS algorithm to find the shortest path commit split point to merge
     * -- Creates the commit, picking the shortest path as the new head parent
     */
    public void mergeCommand(String mergeBranchName) {
        merge mergeFile = new merge();
        mergeFile.merge(mergeBranchName);
    }


    /**
     * addRemote method description:
     * -- Essentially, this command simply creates two things:
         * -- A File, named [remoteName]_dirPath, in a directory named remoteDirectories
             * -- It stores the full path of the remote directory
         * -- An empty directory in the branches directory named [remoteName]
     */
    public void addRemoteCommand(String remoteName, String directoryName) {
        // Check if a remote exists with that name
            // if so, return fail case with this message: "A remote with that name already exists."
        File branchFile = join( ".gitlet/branches/", remoteName);
        if (branchFile.exists()) {
            System.out.println("A remote with that name already exists.");
            return;
        }

        // Make new remoteCommand object
        // Call the addRemote method with the remoteCommand object
        addRemote remote = new addRemote();
        remote.setRemoteDirectoryPersistence(remoteName, directoryName);

    }

    /**
     * RemoveRemote method description:
     * -- A simple command that recursively deletes all files and Directory created
         * -- in addRemote command
     */
    public void removeCommand(String remoteName) {
        //If a remote with the given name does not exist, print the error message
        File branchFile = join( ".gitlet/branches/", remoteName);
        if (!(branchFile.exists())) {
            System.out.println("A remote with that name does not exist.");
            return;
        }

        // Delete file recursively, then delete the directory itself
        String remoteBranchDirectory = ".gitlet/branches/" + remoteName;
        File remoteDirectory = new File(remoteBranchDirectory);
        for (File rmDir : Objects.requireNonNull(remoteDirectory.listFiles())) {
            rmDir.delete();
        }
        remoteDirectory.delete();
    }



    /**
     * fetchCommand method description:
     * -- Gets the remote commits and copies them into the CWD repository.
     * -- Creates the remote branch if it does not already exist.
     * -- Copies commit objects and blobs from remote .gitlet to the local repository
     */

    public void fetchCommand(String remoteName, String branchName) {

        fetch remoteFetch = new fetch();
        remoteFetch.fetchRemoteBranch(remoteName, branchName);
    }



    /**
     * pushCommand method description:
     * -- Sends local commits to the remote repository.
     * -- Fast-forwards the remote branch to the local head (only if remote is an ancestor).
     * -- Creates the remote branch if it does not already exist.
     * -- Copies commit objects and blobs from local .gitlet to the remote.
     * -- Updates the remote branch file, HEAD, and commit map.
     */

    public void pushCommand(String remoteName, String branchName) {

        // Error Check
        addRemote remote = new addRemote();
        String remoteDirectoryName = remote.getRemoteDirectory(remoteName);
        File remoteDir = new File(remoteDirectoryName + "/.gitlet");
        if (!(remoteDir.exists())) {
            System.out.println("Remote directory not found.");
            return;
        }

        // Create push object, and Run the "Push Command"
        push pushCom = new push();
        pushCom.pushCommand(remoteDirectoryName, branchName, remoteDir);

    }


    /**
     * pullCommand method description:
     * -- A dangerous command, that combines both fetch command, AND MERGE COMMAND
     */

    public void pullCommand(String remoteName, String branchName) {
        fetchCommand(remoteName, branchName);
        mergeCommand(remoteName + "/" + branchName);

    }

    /**
     * fetchAndPushFileHandler Helper Method description:
     * -- Saves Objects into the objects file of the desired File
     * -- Save Blobs into the Blobs file of the desired file
     * -- The desired file is derived from the blob file that is passed into the function
     * -- NOTE: This method represents a failure to focus on writing code, and being overly obsessed with
         * making sure dependencies between files (in this case fetch and push) are accounted for
         * rather than writing clean, readable, and easily adjustable code
     */
    public void fetchAndPushFileHandler(Commit updatedHead, String dirPath, TreeMap<String, String> blobs, File blobFile) {
        String commitFileName = "";
        // Handle updating Commit Object Folder
        String objectDirectory = blobFile.getAbsolutePath().substring(0, blobFile.getAbsolutePath().length() - 5)
                + "objects";
        do {
            commitFileName = updatedHead.getCommitSHA();
            File newCommitFile = join(objectDirectory, commitFileName);
            Utils.writeObject(newCommitFile, updatedHead);
            updatedHead = updatedHead.getPreviousCommit(updatedHead);
        } while (updatedHead.getParentID() != null);

        // Handle updating blob Files folder
        for (Map.Entry<String, String> entry : blobs.entrySet()) {
            File newBlobFile = join(blobFile, entry.getValue());
            if (!newBlobFile.exists()) {
                String contentsOfRemoteFile = readContentsAsString(new File(dirPath + "/.gitlet/blobs/" +
                        entry.getValue()));
                writeContents(newBlobFile, contentsOfRemoteFile);
            }
        }
    }

    /**
     * Fetch and Push Helper Method description:
     * -- Another helper method, created because of poor programming practices
         * while originally creating fetch and push method

     */
    public Commit getHeadCommitFromAnyDirectory(String directoryName, String branchName) {
        File remoteBranch = join(directoryName, ".gitlet/branches/", branchName);
        String remoteHeadCommitID = readContentsAsString(remoteBranch);
        File remoteHeadObject = join(directoryName, ".gitlet/objects/",remoteHeadCommitID);
        return readObject(remoteHeadObject, Commit.class);
    }


    public File getCwd() {
        return this.cwd;
    }
    public File getGitlet() {
        return this.gitlet;
    }
    public File getBlobs() {
        return this.blobs;
    }
    public File getObjects() {
        return this.objects;
    }
    public File getBranch() {
        return this.branch;
    }
    public StagingArea getStagingArea() {
        return this.stagingArea;
    }
    public Head getHead() {
        return this.head;
    }
}