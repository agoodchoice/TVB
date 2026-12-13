package com.etnet.ui.chart.drawtools;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;



/**
 * @author ShineZeng
 * @date 20190425
 */
public class ChartFileUtil {

    /**
     * @param fileNamePtn:
     *            any regexPtn
     */
//    public static File[] getAllFiles(String dirPath, String fileNamePtn) {
//        return getAllFiles(dirPath, new FilenamePattenFilter(fileNamePtn));
//    }
	private static final String newline = System.getProperty("line.separator");
	
    public static File[] getAllFiles(String dirPath, FilenameFilter fileFilter) {
        if (dirPath == null || dirPath.length() == 0) {
            return null;
        }

        File file = new File(dirPath);
        if (!file.exists()) {
            return null;
        }
        if (fileFilter == null) {
            return file.listFiles();
        }

        return file.listFiles(fileFilter);
    }

    /**
     * @param ptnStr:
     *            regexPtn with group(regex segment between "(" and ")"),
     * @return: will return string match by groupStr in ptnStr
     * @sample: fileNamePtn:"(.*)" is group of "(.*)\\.MultiChart\\.lyt$"
     */
    public static String[] getFileNames(File[] files, String ptnStr) {
        String[] rs = new String[files.length];
        if (ptnStr == null) {
            for (int i = 0; i < rs.length; i++) {
                rs[i] = files[i].getName();
            }
        } else {
            Pattern ptn = Pattern.compile(ptnStr);
            for (int i = 0; i < rs.length; i++) {
                Matcher m = ptn.matcher(files[i].getName());
                if (m.matches()) {
                    rs[i] = m.group(1);
                } else {
                    rs[i] = files[i].getName();
                }
            }
        }
        return rs;
    }

    public static void readProperties(String fileName, Map data) {

    }

    public static void saveStringLog(String fileName, String str, boolean needNewLine) {
    	List<String> list = new ArrayList<String>(1);
    	list.add(str);
    	
    	saveStringLog(fileName, list, needNewLine);
    }
    
    public static synchronized void saveStringLog(String fileName, List<String> list, boolean needNewLine) {
    	BufferedWriter  writer = null;
    	try {
			writer = new BufferedWriter(new FileWriter(fileName, true));
			for(String string: list) {
				writer.write(string);
				if(needNewLine) {
					writer.write(newline);
				}
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
            try {
                // Close the writer regardless of what happens...
            	if(writer != null) {
            		writer.close();
            	}
            } catch (Exception e) {
            }
        }
    }
    
    public static boolean saveSerial(String fileName, Object data) {
        int i;
        if ((i = fileName.lastIndexOf(File.separator)) > 0) {
            entrueExistsPath(fileName.substring(0, i));
        }
        OutputStream out = null;
        ObjectOutputStream oo = null;
        try {
            out = new FileOutputStream(fileName);
            oo = new ObjectOutputStream(new BufferedOutputStream(out));
            oo.writeObject(data);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            close(oo);
            close(out);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T loadSerial(String fileName) {
        File f = new File(fileName);
        if (!f.exists()) {
            return null;
        }
        InputStream in = null;
        ObjectInputStream oi = null;
        try {
            in = new FileInputStream(fileName);
            oi = new ObjectInputStream(new BufferedInputStream(in));
            return (T) oi.readObject();
        } catch (InvalidClassException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            close(oi);
            close(in);
        }
        return null;
    }

    public static void removeFilesUnderUserDir(String dir, String fileFilerName) {
        StringBuilder sb = null;//new StringBuilder(HVResMgr.getUserFilePath());
        // boolean endWithSp;
        if (dir != null && (dir = dir.trim()).length() > 0) {
            if (dir.startsWith(File.separator)) {
                sb.append(dir);
            } else {
                sb.append(File.separator).append(dir);
            }
        }

        String path = sb.toString();

        File file = new File(path);

        File[] fs = file.listFiles();

        for (File f : fs) {
            if (f.isFile() && f.getPath().indexOf(fileFilerName) > 0) {
                f.delete();
            }
        }

        return;
    }

    public static String getPathUnderUserDir(String dir, String fileName) {
        StringBuilder sb = null;//new StringBuilder(HVResMgr.getUserFilePath());
        boolean endWithSp;
        if (dir != null && (dir = dir.trim()).length() > 0) {
            if (dir.startsWith(File.separator)) {
                sb.append(dir);
            } else {
                sb.append(File.separator).append(dir);
            }
            endWithSp = dir.endsWith(File.separator);
        } else {
            endWithSp = false;
        }
        if (fileName != null && (fileName = fileName.trim()).length() > 0) {
            if (endWithSp) {
                sb.append(fileName);
            } else {
                sb.append(File.separator).append(fileName);
            }
        }
        return sb.toString();
    }

    public static void entrueExistsPath(String path) {
        if (path.endsWith(File.separator)) {
            path = path.substring(0, path.length() - File.separator.length());
        }
        if (path.length() == 0) {
            return;
        }
        File file = new File(path);
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    public static boolean exists(String path) {
        return new File(path).exists();
    }

    public static boolean rmFile(String file) {
        return rmFile(file, false);
    }

    public static boolean rmFile(String file, boolean onNoEmptyDir) {
        return rmFile(new File(file), onNoEmptyDir);
    }

    public static boolean rmFile(File file, boolean onNoEmptyDir) {
        if (file.exists()) {
            if (onNoEmptyDir && file.isDirectory()) {
                File[] subFiles = file.listFiles();
                for (int i = 0; i < subFiles.length; i++) {
                    rmFile(subFiles[i], onNoEmptyDir);
                }
            }
            file.delete();
            return true;
        }
        return false;
    }

    public static boolean rename(String oldPath, String newPath) {
        File f = new File(oldPath);
        if (f.exists()) {
            return f.renameTo(new File(newPath));
        }
        return false;
    }

    static void close(Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException e) {
            }
        }
    }

//    static class FilenamePattenFilter implements FilenameFilter {
//        private Pattern ptn;
//
//        public FilenamePattenFilter(String ptnStr) {
//            ptn = Pattern.compile(ptnStr);
//        }
//
//        @Override
//        public boolean accept(File dir, String name) {
//            return ptn.matcher(name).matches();
//        }
//    };
}
