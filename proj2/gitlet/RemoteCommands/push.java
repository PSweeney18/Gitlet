package gitlet.RemoteCommands;

import gitlet.Commands.Commit;
import gitlet.versionControl.Repository;

import java.io.File;
import java.util.Objects;

import static gitlet.Utils.*;
import static gitlet.Utils.join;

    public class push {

    public push() {

    }

    public void pushCommand(String remoteDirectoryName, String branchName, File remoteDir) {
        Repository repo = new Repository();

        // Get current Object Head
        String currentHeadCommit = repo.getHead().headGetter();
        File cwdHeadObject = join(repo.getCwd().getPath(), ".gitlet/objects/", currentHeadCommit);
        Commit updatedFetchHead = readObject(cwdHeadObject, Commit.class);

        // Check to see if the currentHead commit contains the remote head commit
        Commit otherRemoteHead = repo.getHeadCommitFromAnyDirectory(remoteDirectoryName, branchName);


        if (!(isFastForwardAllowed(updatedFetchHead, otherRemoteHead))) {
            System.out.println("Please pull down remote changes before pushing.");
            System.exit(0);
        }

        // Update the remote directories blob directory and object directory
        File blobFile = new File(remoteDirectoryName, "/.gitlet/blobs/");
        repo.fetchAndPushFileHandler(updatedFetchHead, repo.getCwd().getPath(), updatedFetchHead.getBlobs(), blobFile);

        // Update the remote's branch file, head file, and EntireCommitMap file
        writeContents(join(remoteDir, "branches", branchName), currentHeadCommit);
        writeContents(new File(remoteDir, "/head"), currentHeadCommit);
        writeObject(join(remoteDir, "EntireCommitMap"),
                readObject(join(".gitlet/objects/",
                        repo.getHead().headGetter()), Commit.class).getBlobs());
    }


    // Helper method, used to check if the Remote Directory's head, is farther along then ours
    // This check is essentially to make sure that we are doing a fast forward push,
        // because if the cwd head IS in the remoteHead linked list, then the remote directory is ahead
    public boolean isFastForwardAllowed (Commit cwdHead, Commit remoteHead) {
        while(cwdHead.getParentID() != null) {
            if (cwdHead.getCommitSHA().equals(remoteHead.getCommitSHA())) {
                return true;
            }
            cwdHead = cwdHead.getPreviousCommit(cwdHead);

        }

        return false;
    }

}
