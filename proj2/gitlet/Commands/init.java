package gitlet.Commands;


import gitlet.versionControl.Repository;
import gitlet.Utils;

import java.io.File;
import java.util.Date;
import java.util.TreeMap;


import static gitlet.Utils.*;


public class init extends Repository {

    public init() {

    }

    public void makeInitialCommit() {
        Repository repo = new Repository();

        // Create the initial commit and save the commit and file hash to the treeMap
        Commit initialCommit = new Commit("initial commit", new Date(0), null, new TreeMap<>());
        File initFile = join(repo.getGitlet(), "objects/" + initialCommit.getCommitSHA());
        Utils.writeObject(initFile, initialCommit);

        // Add the new commit File the master directory and the objects directory
        Utils.writeContents(join(repo.getGitlet(), "branches/master/"), initialCommit.getCommitSHA());

        // Set the Head commit equal to the intial commit and save current branch name
        repo.getHead().headSetter(initialCommit.getCommitSHA());
        repo.getHead().setBranchName("master");
    }

}
