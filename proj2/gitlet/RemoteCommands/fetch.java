package gitlet.RemoteCommands;

import gitlet.Commands.Commit;
import gitlet.versionControl.Repository;

import java.io.File;


import static gitlet.Utils.*;

public class fetch {

    public fetch() {

    }

    public void fetchRemoteBranch(String remoteName, String branchName) {
        // Get remoteDirectoryName
        addRemote remote = new addRemote();
        String remoteDirectoryName = remote.getRemoteDirectory(remoteName);

        // Check if .gitlet file exists in remote Directory
        File remoteDir = new File(remoteDirectoryName + "/.gitlet");
        if (!(remoteDir.exists())) {
            System.out.println("Remote directory not found.");
            return;
        }

        // Check if .gitlet file exists in remote Directory
        File remoteBranchCheck = new File(remoteDirectoryName + "/.gitlet/" + "branches/" + branchName);
        if (!(remoteBranchCheck.exists())) {
            System.out.println("That remote does not have that branch.");
            return;
        }

        // Get remote Head commit of the branch we want to fetch
        Repository repo = new Repository();
        Commit updatedFetchHead = repo.getHeadCommitFromAnyDirectory(remoteDirectoryName, branchName);

        // Update file, so that the head Commit is the current HEAD in branch named after remoteName/branchName
        File newF = join(".gitlet", "branches/", remoteName + "/" + branchName);
        writeContents(newF, updatedFetchHead.getCommitSHA());

        // Update Objects and Blobs Folders
        File blobFile = new File(System.getProperty("user.dir") + "/.gitlet/blobs/");
        repo.fetchAndPushFileHandler(updatedFetchHead, remoteDirectoryName, updatedFetchHead.getBlobs(), blobFile);
    }









}
