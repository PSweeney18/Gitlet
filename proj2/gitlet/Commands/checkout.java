package gitlet.Commands;

import gitlet.versionControl.Repository;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static gitlet.Utils.*;

public class checkout {

    public checkout() {

    }

    public void checkOutFile(String fileName) {
        Repository repo = new Repository();
        File headObject = join(".gitlet/objects/", readContentsAsString(join(".gitlet/", "head")));
        String blobHash = readObject(headObject, Commit.class).getBlobs().get(fileName);
        if (blobHash != null) {
            String headVersionContents = readContentsAsString(join(".gitlet/blobs", blobHash));
            Path currentWorkingPath = Paths.get(repo.getCwd() + "/" + fileName);
            try {
                Files.writeString(currentWorkingPath, headVersionContents, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            System.out.println("File does not exist in that commit.");
        }
    }

    public void checkoutBranch(String branchName) {
        Repository repo = new Repository();
        File checkoutExistingBranch = join(".gitlet/branches/", branchName);
        outputCommands output = new outputCommands();
        if (!checkoutExistingBranch.exists()) {
            System.out.println("No such branch exists.");
            return;
        } else if (output.getUntrackedFiles().size() > 0) {
            System.out.println("There is an untracked file "
                    + "in the way; delete it, or add and commit it first.");
            return;
        } else if (branchName.equals(repo.getHead().getBranchName())) {
            System.out.println("No need to checkout the current branch.");
            return;
        }
        repo.getHead().writeHeadCommitFiles(checkoutExistingBranch, false);
        updateHeadAndActiveBranch(branchName);
        Commit currentHead = readObject(join(".gitlet/objects/",
                repo.getHead().headGetter()), Commit.class);
    }

    /**
     * Helper method that updates the active Head and branch in checkout branch command
     * -- Updates the active commit map in file storage to be the HEAD of the new branch
     */
    public void updateHeadAndActiveBranch(String branchName) {

        Repository repo = new Repository();
        writeContents(join(".gitlet/", "head"), readContentsAsString(
                join(".gitlet/branches/", branchName)));
        repo.getHead().setBranchName(branchName);
        repo.getHead().headSetter(readContentsAsString(join(".gitlet/branches", branchName)));
        writeObject(join(".gitlet/", "EntireCommitMap"),
                readObject(join(".gitlet/objects/", repo.getHead().headGetter()),
                        Commit.class).getBlobs());
    }
}
