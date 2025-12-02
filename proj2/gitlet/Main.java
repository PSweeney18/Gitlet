package gitlet;

import gitlet.versionControl.Repository;

import static gitlet.Utils.join;

/** Driver class for Gitlet, a subset of the Git version-control system.
 *  @author TODO
 */
public class Main {

    /** Usage: java gitlet.Main ARGS, where ARGS contains
     *  <COMMAND> <OPERAND1> <OPERAND2> ... 
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Please enter a command.");
            return;
        }

        else if (!(args[0].equals("init")) && !(join(System.getProperty("user.dir"), ".gitlet/").exists())) {
            System.out.println("Not in an initialized Gitlet directory.");
            return;
        }


        String firstArg = args[0];
        Repository repo = new Repository();
        // TODO: Ensure user input a proper command and file argument
        switch(firstArg) {
            case "init":
                // TODO: handle the `init` command
                repo.initCommand();
                break;
            case "add":
                // TODO: handle the `add [filename]` command
                    repo.addCommand(args[1]);
                break;
            case "commit":
                //TODO: handle the 'commit [message]' command
                    repo.commitCommand(args[1]);
                break;
            case "rm":
                //TODO: handle the 'rm [filename]' command
                    repo.rmCommand(args[1]);
                break;
            case "log":
                //TODO: handle the 'log' command
                repo.logCommand();
                break;
            case "global-log":
                //TODO: handle the 'global-log' command
                repo.globalLogCommand();
                break;
            case "find":
                //TODO: handle the 'find [commit message]' command
                repo.findCommand(args[1]);
                break;
            case "status":
                //TODO: handle the 'find [commit message]' command
                repo.statusCommand();
                break;
            case "checkout":
                //TODO: handle the 'checkout -- [file name]' command
                //TODO: handle the 'checkout [branch name]' command
                //TODO: handle the 'checkout [commit id] -- [file name]' command
                if (args.length == 2){
                    repo.checkoutBranchCommand(args[1]);
                } else if (args.length == 3) {
                    if (args[1].equals("--")) {
                        repo.checkoutFileCommand(args[2]);
                    } else {
                        System.out.println("Incorrect operands.");
                    }
                } else {
                    if (args[2].equals("--")) {
                        repo.checkoutCommitFileCommand(args[1], args[3]);
                    }
                    else {
                        System.out.println("Incorrect operands.");
                    }
                }
                break;
            case "branch":
                //TODO: handle the 'branch [branch name]' command
                repo.branchCommand(args[1]);
                break;
            case "rm-branch":
                //TODO: handle the 'rm-branch [branch name]' command
                repo.rmBranchCommand(args[1]);
                break;
            case "reset":
                //TODO: handle the 'reset [commit id]' command
                repo.resetCommand(args[1]);
                break;
            case "merge":
                //TODO handle the 'merge [branch name]' command
                repo.mergeCommand(args[1]);
                break;

            // TODO: All of the server protocol methods
            case "add-remote":
                //TODO: handle the 'branch [branch name]' command
                repo.addRemoteCommand(args[1], args[2]);
                break;
            case "rm-remote":
                repo.removeCommand(args[1]);
                break;
            case "push":
                repo.pushCommand(args[1], args[2]);
                break;
            case "pull":
                repo.pullCommand(args[1], args[2]);
                break;
            case "fetch":
                //TODO: handle the 'branch [branch name]' command
                repo.fetchCommand(args[1], args[2]);
                break;
            default:
                System.out.println("No command with that name exists.");
        }
    }
}