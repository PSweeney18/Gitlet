package gitlet.RemoteCommands;

import gitlet.Utils;
import gitlet.versionControl.Repository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static gitlet.Utils.*;

public class addRemote {

    public addRemote() {

    }


    /*
    * This is a helper function, that ultimately stores all remote directory names in a single file
    * It stores the name of directory as a string, by appending them to the end each time
    *
    * --- NOTE: This assumes that the remoteDirectory is in the same parent Folder as the CWD
    * */
    public void setRemoteDirectoryPersistence(String remoteName, String directoryName) {

            // Current working directory
            String cwd = System.getProperty("user.dir");

            // Go one directory up
            String parentPath = cwd.replace("/" + new File(cwd).getName(), "");

            // Combine with the directoryName
            String path = parentPath + "/" + directoryName;

            // Remove ".." directory stepping
            path = path.replace("/../", "/");

            // Remove occurrences of "/.gitlet" or ending ".gitlet"
            path = path.replace("/.gitlet", "");

            // Make sure no trailing slash remains accidentally
            if (path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }


            // Create new Directory for the branch we WILL IN THE FUTURE, place branches we fetch/Push with this remote
            String remoteNameBranchDir = join(".gitlet", "branches/", remoteName).toString();
            var paths = Path.of(remoteNameBranchDir);
            try {
                Files.createDirectories(paths);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            // Save to .gitlet/remoteDirectories/<remoteName>
            File remoteFile = new File(".gitlet/branches/" + remoteName, remoteName + "_dirPath");
            writeContents(remoteFile, path);

    }

    public String getRemoteDirectory(String remoteName) {
        File directoryList = join(".gitlet/", "branches/", remoteName + "/" + remoteName + "_dirPath");
        return readContentsAsString(directoryList);
    }




}
