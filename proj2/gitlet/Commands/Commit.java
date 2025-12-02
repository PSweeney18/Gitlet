package gitlet.Commands;
import gitlet.versionControl.Repository;
import gitlet.Utils;

import java.io.*;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

import static gitlet.Utils.*;

/** Represents a gitlet commit object.
 *  Creates a snapshot of the current file version state
 *  Saves each snapshot commit into objects directory
 *  Finally, it saves the actual files into a blobs directory
 *  @Paul_Sweeney
 */
public class Commit implements Serializable {

    /** The message of this Commit */
    private String message;

    /** The timestamp of this commit */
    private Date timestamp;

    /** The hexadecimal hash address to track the previous commit snapshot */
    private String parentID;

    /** The string representing the SHA-1 hash of the current commit */
    private String commitHash;

    /** The Hashmap representing the files to be committed from staging area */
    private TreeMap<String, String> commitBlobs; //sha1 file, sha1 blob

    /** The file representing the commits being made */
    private File fileBlob = new File(".gitlet/EntireCommitMap");

    /** The file representing the commits being made */
    private File removeFiles = new File(".gitlet/removedCommitFiles");

    /** The string representing the HEAD commit UID of a branch that has been merged
     * -- This is used when merging two branches, as there is now a commit with two parent commits
     */
    private String otherParentID;


    /**
     * Creates a commit by taking everything in as a string, and a new TreeMap for the Blobs
     */
    public Commit(String msg, Date time, String commitId, TreeMap<String, String> blobs) {
        this.message = msg;
        this.timestamp = time; // Represent the epoch date time (Date(0))
        this.parentID = commitId;
        this.commitHash = hashCommit(this);
        this.commitBlobs = makeNewFileMap(blobs);
    }

    /**
     * Implements the SHA-1 Hashing to create the git commit SHA-1 Hash
     * Returns the hash value associated with the file address
     */
    public String hashCommit(Commit commit) {
        try {
            // Create a new MessageDigest for SHA-1
            MessageDigest mDigest = MessageDigest.getInstance("sha1");

            // Convert the Commit object to a byte array
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(commit);
            byte[] commitBytes = baos.toByteArray();

            // Add the byte array of the Commit object to the MessageDigest
            mDigest.update(commitBytes);

            // Calculate the SHA-1 hash and return it as a hexadecimal string
            byte[] shaHash = mDigest.digest();
            return new BigInteger(1, shaHash).toString(16);
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    /** Removes any files not present in the commit file*/
    @SuppressWarnings("unchecked")
    public void setRemoveArrayFile(String fileName) {
        File removedFiles = new File(join(".gitlet/removedCommitFiles").toURI());
        if (!removedFiles.exists()) {
            removeFiles = new File(".gitlet/removedCommitFiles");
            ArrayList<String> removeArray = new ArrayList<>();
            removeArray.add(fileName);
            writeObject(removeFiles, removeArray);
            writeObject(removedFiles, removeArray);
        } else {
            ArrayList<String> newRemoveMap = getCommitRemovedFiles();
            newRemoveMap.add(fileName);
            writeObject(removeFiles, newRemoveMap);
            writeObject(removedFiles, newRemoveMap);
        }
    }

    /** Returns the List holding any files that have been removed from current commitMap */
    @SuppressWarnings("unchecked")
    public ArrayList<String> getCommitRemovedFiles() {
        if (!removeFiles.exists()) {
            return new ArrayList<>();
        }

        return readObject(removeFiles, ArrayList.class);
    }



    /** Returns the sha-1 hash of the commit object */
    public String getCommitSHA() {
        return this.commitHash;
    }

    /** Returns the file blobs of the objects stored in the TreeMap */
    public TreeMap<String, String> getBlobs() {
        return this.commitBlobs;
    }

    /** Returns the parentID sha1 hash of the previous commit */
    public String getParentID() {
        return this.parentID;
    }

    /** Saves the HEAD commit of the branch that has been merged -- commit has two parents */
    public void setSecondCommitParent(String secondCommitID) {
        this.otherParentID = secondCommitID;
    }

    public String getSecondCommitParent() {
        return this.otherParentID;
    }

    public Commit getPreviousCommit(Commit curCommit) {
        String parentID = curCommit.getParentID();
        Repository repo = new Repository();
        File objectsFile = repo.getObjects();
        for (File commitFile : Objects.requireNonNull(objectsFile.listFiles())) {
            String fullPath = commitFile.getName();
            String commitID = fullPath.substring(fullPath.lastIndexOf("/") + 1);
            if (commitID.equals(parentID)) {
                return readObject(commitFile, Commit.class);
            }
        }
        return curCommit;
    }

    /** Updates the BlobMap each time a commit occurs */
    @SuppressWarnings("unchecked")
    public TreeMap<String, String> makeNewFileMap(TreeMap<String, String> blobMap) {
        TreeMap<String, String> newMap = new TreeMap<>(blobMap);
        writeObject(fileBlob, newMap);
        return (TreeMap<String, String>) readObject(fileBlob, TreeMap.class);
    }


    public void storeCommit(Commit newCommit, String otherBranchName) {
        // Generate a unique filename for the commit object
        String commitFilename = newCommit.getCommitSHA();
        Repository repo = new Repository();
        // Store the commit
        File newCommitFile = join(repo.getGitlet(), "objects/" + commitFilename);
        Utils.writeObject(newCommitFile, newCommit);

        // Update head pointer and active branch SHA
        repo.getHead().headSetter(newCommit.getCommitSHA());
        writeContents(join(repo.getBranch(), repo.getHead().getBranchName()),
                newCommit.getCommitSHA());

        // Update branch in other commit when merging
        if (otherBranchName != null) {
            writeContents(join(".gitlet/branches/", otherBranchName), newCommit.getCommitSHA());
        }
    }




    /**
     * Clears all the files present in the staging directory
     */
    public void clearStageDirectory() {
        Repository repo = new Repository();
        for (File f : join(repo.getGitlet(), "staging").listFiles()) {
            f.delete();
        }
    }

    /**
     * createNewCommit Method Description:
     * -- Takes the message for the new file as input
     * -- Pulls all the files from the stage directory ready to be committed
     * -- Create a new map containing the files from the current HEAD map
     * -- Returns a commit representing the combination of the head commit and the add files
     */

    public Commit createNewCommit(String message) {

        Repository repo = new Repository();

        // Get all the files listed in the stageMap and the current commit
        TreeMap<String, String> stageFiles = repo.getStagingArea().getFileMap();
        Commit currentCommit = readObject(join(repo.getObjects(),
                repo.getHead().headGetter()), Commit.class);

        // Create a new map using the previous Head and add the new files in
        TreeMap<String, String> headMap = new TreeMap<>();
        headMap.putAll(currentCommit.getBlobs());

        // Create a new commit holding only the files that have been changed
        for (Map.Entry<String, String> entry : stageFiles.entrySet()) {
            String currentHash = currentCommit.getBlobs().get(entry.getKey());
            String stageHash = entry.getValue();

            //Only add files that have not been created before or are modified to the commit
            if (currentHash == null || !currentHash.equals(stageHash)) {
                // Stores map as <filename, addBlobHash>
                headMap.put(entry.getKey(), entry.getValue());

            }

            File hashFile = join(repo.getGitlet(), "staging/" + entry.getValue());
            File newCommitFile = new File(".gitlet/blobs/" + entry.getValue());

            // Stores the file contents(blob) in a file on the path .gitlet/blobs/blobHash
            writeContents(newCommitFile, readContents(hashFile));
        }
        // Create new commit
        Commit newCommit = new Commit(message, new Date(), currentCommit.getCommitSHA(), headMap);

        // Set the Commit equal to the value calculated
        // NOTE: The reason this happens because we need to create temporary commits initially,
            // before creating the commit.
            // Theoretically, we could create another class to make this less odd, but for now this works

        this.message = message;
        this.timestamp = new Date();
        this.parentID = currentCommit.getCommitSHA();
        this.commitHash = hashCommit(this);
        this.commitBlobs = makeNewFileMap(headMap);


        return newCommit;
    }



    /** Returns the date for the given commit */
    public Date getDate() {
        return this.timestamp;
    }

    /** Returns the message for the given commit */
    public String getMessage() {
        return this.message;
    }

}

