package gitlet.Commands;

import gitlet.versionControl.Repository;
import gitlet.Utils;

import java.io.File;

import static gitlet.Utils.join;
import static gitlet.Utils.readObject;

public class add extends Repository {



    public add() {


    }

    public void addFile(File workingFile, String fileName) {
        Repository repo = new Repository();
        byte[] workingBlob = Utils.readContents(workingFile);
        String blobHash = Utils.sha1(workingBlob);
        String headCommitParent = readObject(join(repo.getObjects(),
                repo.getHead().headGetter()), Commit.class).getParentID();
        String currentHash = readObject(join(repo.getObjects(),
                repo.getHead().headGetter()), Commit.class).getBlobs().get(fileName);

        // If the file being staged only has the init commit saved or equals the current commit
        // Then, remove it if it exists and do not add the files to the staging area
        if (headCommitParent != null && (currentHash != null && currentHash.equals(blobHash))) {
            if (repo.getStagingArea().getRemoveFilesList().contains(fileName)) {
                repo.getStagingArea().deleteRemoveFiles(fileName);
                return;
            }
            File removeFiles = join(".gitlet/staging/", blobHash);
            if (removeFiles.exists()) {
                repo.getStagingArea().getFileMap().remove(blobHash);
                removeFiles.deleteOnExit();
            }
            return;
        }

        // Else write in the contests to the staging directory and insert into the staging HashMap

        Utils.writeContents(join(".gitlet/staging/", blobHash), workingBlob);
        repo.getStagingArea().addFiles(fileName, blobHash);
    }

}
