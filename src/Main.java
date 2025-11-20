import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileListMaker
{
    public static void main(String[] args)
    {
        Scanner in = new Scanner(System.in);

        ArrayList<String> list = new ArrayList<>();
        boolean finished = false;
        boolean needsToBeSaved = false;
        String currentFileName = "";

        try
        {
            while (!finished)
            {
                String choice = displayMenu(in, list);

                switch (choice.toUpperCase())
                {
                    case "A":
                        addItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "D":
                        deleteItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "I":
                        insertItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "M":
                        moveItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "V":
                        viewList(list);
                        break;

                    case "C":
                        if (!list.isEmpty() && SafeInput.getYNConfirm(in, "Clear thislist?"))
                        {
                            list.clear();
                            needsToBeSaved = true;
                            System.out.println("The list has been cleared.");
                        }
                        break;

                    case "O":
                        if (needsToBeSaved && !list.isEmpty())
                        {
                            if (SafeInput.getYNConfirm(in, "There are changes you haven't saved. Would you like to save?"))
                            {
                                if (!currentFileName.isEmpty())
                                {
                                    saveFile(list, currentFileName);
                                }
                                else
                                {
                                    currentFileName = promptForFileName(in);
                                    saveFile(list, currentFileName);
                                }
                                needsToBeSaved = false;
                            }
                        }

                        currentFileName = promptForFileName(in);
                        list = loadFile(currentFileName);
                        needsToBeSaved = false;
                        System.out.println("List has been loaded from " + currentFileName);
                        break;

                    case "S":
                        if (currentFileName.isEmpty())
                        {
                            currentFileName = promptForFileName(in);
                        }
                        saveFile(list, currentFileName);
                        needsToBeSaved = false;
                        System.out.println("The list has been saved");
                        break;

                    case "Q":
                        if (needsToBeSaved && !list.isEmpty())
                        {
                            if (SafeInput.getYNConfirm(in, "There are changes you haven't saved. Would you like to save?"))
                            {
                                if (currentFileName.isEmpty())
                                {
                                    currentFileName = promptForFileName(in);
                                }
                                saveFile(list, currentFileName);
                                System.out.println("List has been saved");
                            }
                        }
                        finished = true;
                        break;
                }
            }
        }
        catch (IOException e)
        {
            System.out.println("error: " + e.getMessage());
        }

        System.out.println("See ya");
    }

    private static String displayMenu(Scanner in, ArrayList<String> list)
    {
        System.out.println("\nLIST MAKER");
        if (list.isEmpty())
        {
            System.out.println("Current list is empty.");
        }
        else
        {
            System.out.println("Current List:");
            for (int i = 0; i < list.size(); i++)
            {
                System.out.printf("  %d. %s\n", i + 1, list.get(i));
            }
        }

        return SafeInput.getRegExString(in,
                "\nChoose an option:\n" +
                        "A – Add item\n" +
                        "D – Delete item\n" +
                        "I – Insert item\n" +
                        "M – Move item\n" +
                        "V – View list\n" +
                        "C – Clear list\n" +
                        "O – Open list file\n" +
                        "S – Save list file\n" +
                        "Q – Quit\n" +
                        "Choice", "[AaDdIiMmVvCcOoSsQq]");
    }


    private static void addItem(Scanner in, ArrayList<String> list)
    {
        String item = SafeInput.getNonZeroLenString(in, "What would you like to add?");
        list.add(item);
    }

    private static void deleteItem(Scanner in, ArrayList<String> list)
    {
        if (list.isEmpty())
        {
            System.out.println("List is empty.");
            return;
        }

        int item = SafeInput.getRangedInt(in, "What would you like to delete?", 1, list.size());
        list.remove(item - 1);
    }

    private static void insertItem(Scanner in, ArrayList<String> list)
    {
        if (list.isEmpty())
        {
            System.out.println("List is empty. Lets add something.");
            addItem(in, list);
            return;
        }

        int index = SafeInput.getRangedInt(in, "Insert at position:", 1, list.size() + 1);
        String item = SafeInput.getNonZeroLenString(in, "What would you like to insert?");
        list.add(index - 1, item);
    }

    private static void moveItem(Scanner in, ArrayList<String> list)
    {
        if (list.size() < 2)
        {
            System.out.println("Add more items before moving.");
            return;
        }

        viewList(list);

        int from = SafeInput.getRangedInt(in, "Move from:", 1, list.size());
        int to = SafeInput.getRangedInt(in, "Move to:", 1, list.size());

        String item = list.remove(from - 1);
        list.add(to - 1, item);

        System.out.println("Item has been moved.");
    }

    private static void viewList(ArrayList<String> list)
    {
        if (list.isEmpty())
        {
            System.out.println("List is empty.");
            return;
        }

        System.out.println("YOUR LIST");
        for (int i = 0; i < list.size(); i++)
        {
            System.out.printf("%d. %s\n", i + 1, list.get(i));
        }
    }

    private static void saveFile(ArrayList<String> list, String filename) throws IOException
    {
        Path file = Paths.get(filename + ".txt");
        Files.write(file, list);
    }

    private static ArrayList<String> loadFile(String filename) throws IOException
    {
        Path file = Paths.get(filename + ".txt");
        List<String> loaded = Files.readAllLines(file);
        return new ArrayList<>(loaded);
    }

    private static String promptForFileName(Scanner in)
    {
        return SafeInput.getNonZeroLenString(in, "Enter the name of the file (no extension):");
    }
}



