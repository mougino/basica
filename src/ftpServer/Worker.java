/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package ftpServer;

import java.util.ArrayList;	// -humpty: use an array of files for LIST instead of strings
import java.util.Date;
import java.util.Locale;
import java.text.SimpleDateFormat;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Class for a FTP server worker thread.
 *
 * @author Moritz Stueckler (SID 20414726)
 *
 */
/* hFTPS	Modified by -humpty and -mougino
 * 		v1.0 Nov 2020 for android basica + enhancements
 *      v1.1 Sep 2021 added RNFR, RNTO to rename a path
 *		v1.2 Nov 2021 allow changeable user,password and welcome string
 *		v1.3 Apr 2022 Improved compatibilty.
 *		v1.4 Nov 2023 Force LIST dates to english.
 *		v1.5 (see Server.java)
 *		v1.6 Dec 2026 Support SIZE, MDTM, NOOP, ALLO, OPTS, absolute STOR/RETR paths,
 *		              and safe dataSocket cleanup for GVFS/Nautilus (Fix #1).
 */

public class Worker extends Thread
{
	/**
	 * Indicating the last set transfer Type
	 */
	private enum transferType {
		ASCII, BINARY
	}

	/**
	 * Indicates the authentification status of a user
	 */
	private enum userStatus {
		NOTLOGGEDIN, ENTEREDUSERNAME, LOGGEDIN
	}

	private enum listType {
		DETAILED,			// for LIST
		NO_DETAIL,			// for NLST
	}

	// Path information
	private String root;							// will take server's root later
	private String currDirectory;

	// Intermediate store
	private File renameFrom = null;

	// control connection
	private Socket controlSocket;
	private PrintWriter controlOutWriter;
	private BufferedReader controlIn;

	// data Connection
	private ServerSocket dataSocket;
	private Socket dataConnection;
	private PrintWriter dataOutWriter;

	private int dataPort;
	private transferType transferMode = transferType.ASCII;

	// user properly logged in?
	private userStatus currentUserStatus = userStatus.NOTLOGGEDIN;
	public static String validUser = "basica";			// (changeable)
	public static String validPassword = "basica";		// (changeable)

	// welcome string identifies app
	public static String welcomeStr="Welcome to the basica's FTP-Server"; // (changeable)

	private boolean quitCommandLoop = false;

	/**
	 * Create new worker with given client socket
	 * @param client the socket for the current client
	 * @param dataPort the port for the data connection
	 */
	public Worker(Socket client, int dataPort)
	{
		super();
		this.controlSocket = client;
		this.dataPort = dataPort;
		this.root = Server.root;					// take the same root as Server
		if (root.endsWith("/")) root=root.substring(0,root.length()-1);	// root never ends with a slash
													// user never gets to see our root, only sees it as "/"
		this.currDirectory = "/";					// always starts with a slash
													// always ends with a slash
													// always relative to our root
	}
	/**
	 * Run method required by Java thread model
	 */
	public void run()
	{

		try
		{
			// Input from client
			InputStreamReader in = new InputStreamReader(controlSocket.getInputStream());
			controlIn = new BufferedReader(in);

			// Output to client, automatically flushed after each print
			controlOutWriter = new PrintWriter(controlSocket.getOutputStream(), true);

			// Greeting
			sendMsgToClient("220 "+welcomeStr);

			// Get new command from client
			String cmd = "";
			while (!quitCommandLoop)	// don't let readline block indefinetly, we need to poll if server stopped
			{
//~				if (controlIn.ready())				// (unreliable - returns true and still blocks)
				if (in.ready())				// if something to read
				{
					cmd = controlIn.readLine();		// get the cmd
					if (cmd!=null) executeCommand(cmd);
				}
				else								// (never gets here if we use controlIn.ready)
				{
					Thread.sleep(100);				// give the cpu some slack
					if (!Server.serverRunning) quitCommandLoop=true;	// check if server stopped
				}
			}//_while

		}//_try
		catch (Exception e)
		{
//~			e.printStackTrace();
			debugOut ("Worker Exception> "+e);
		}
		finally
		{
			// Clean up
			try
			{
//~				controlIn.close();
//~				controlOutWriter.close();
				if (!controlSocket.isClosed()) controlSocket.close();	// should close underlying streams too
				debugOut ("cleanup> Sockets closed and worker stopped");
			}
			catch(IOException e)
			{
//~				e.printStackTrace();
				debugOut ("cleanup> Could not close sockets");
			}
		}

	}//_run
	/**
	 * Main command dispatcher method.
	 * Separates the command from the arguments and dispatches it to single handler functions.
	 * @param c the raw input from the socket consisting of command and arguments
	 */
	private void executeCommand(String c)
	{
		// split command and arguments
		int index = c.indexOf(' ');
		String command = ((index == -1)? c.toUpperCase() : (c.substring(0, index)).toUpperCase());
		String args = ((index == -1)? null : c.substring(index+1, c.length()));

		if (args==null)
		{
//~			debugOut ("args empty");
			args = "";
		}
		debugOut ("Command: " + command + " Args: " + args);

		// dispatcher mechanism for different commands
		switch(command) {
			case "USER":
				handleUser(args);
				break;

			case "PASS":
				handlePass(args);
				break;

			case "PASV":
				handlePasv();
				break;

			case "TYPE":
				handleType(args);
				break;

			case "CDUP":
				args = "..";		// just a convenience for CWD ..

			case "CWD":
				handleCwd(args);
				break;

			case "LIST":
				handleList(args);
				break;

			case "NLST":
				handleNlst(args);
				break;

			case "PWD":
				handlePwd();
				break;

			case "RETR":
				handleRetr(args);
				break;

			case "STOR":
				handleStor(args);
				break;

			case "DELE":
				handleDele(args);
				break;

			case "RNFR":
						handleRnFr(args);	// -humpty rename a path from
						break;
			case "RNTO":
						handleRnTo(args);	// -humpty rename a path to
						break;
			case "QUIT":
				handleQuit();
				break;

			case "EPSV":
				handleEpsv();
				break;

			case "SYST":
				handleSyst();
				break;

			case "FEAT":
				handleFeat();
				break;

			case "PORT":
				handlePort(args);
				break;

			case "EPRT":
				handlePort(parseExtendedArguments(args));
				break;

			case "MKD":
				handleMkd(args);
				break;

			case "RMD":
				handleRmd(args);
				break;

			// Refs #1: Support commands expected by GVFS/Nautilus before/during file transfers
			case "SIZE":
				handleSize(args);
				break;

			case "MDTM":
				handleMdtm(args);
				break;

			case "NOOP":
			case "ALLO":
			case "OPTS":
				sendMsgToClient("200 OK");
				break;

			default:
				sendMsgToClient("502 Command not implemented."); // Refs #1: RFC 959 code for unsupported commands
				break;

		}
	}
	/**
	 * Sends a message to the connected client over the control connection.
	 * Flushing is automatically performed by the stream.
	 * @param msg The message that will be sent
	 */
	private void sendMsgToClient(String msg)
	{
		controlOutWriter.println(msg + '\r');
		debugOut ("sent> "+ msg);
	}
	/**
	 * Send a message to the connected client over the data connection.
	 * @param msg Message to be sent
	 */
	private void sendDataMsgToClient(String msg)
	{
		if (dataConnection == null || dataConnection.isClosed())
		{
			sendMsgToClient("425 No data connection was established");
		}
		else
		{
			dataOutWriter.print(msg + '\r' + '\n');
			debugOut ("data> "+ msg);
		}
	}
	/**
	 * Open a new data connection socket and wait for new incoming connection from client.
	 * Used for passive mode.
	 * @param port Port on which to listen for new incoming connection
	 */
	private boolean openDataConnectionPassive(int port, String connectMsg)
	{
		int timeout = 10000;	// Refs #1: Increased from 3000ms to 10000ms for GVFS multi-connection handshakes
		try
		{
			dataSocket = new ServerSocket(port);
			dataSocket.setSoTimeout(timeout);

			sendMsgToClient(connectMsg);
			dataConnection = dataSocket.accept();

			dataOutWriter = new PrintWriter(dataConnection.getOutputStream(), true);
			debugOut ("Data connection Passive Mode established on port "+port);
		}
		catch (IOException e)
		{
			closeDataConnection();	// Refs #1: Ensure ServerSocket is closed on accept timeout
			return false;
		}
		return true;
	}
	/**
	 * Connect to client socket for data connection.
	 * Used for active mode.
	 * @param ipAddress Client IP address to connect to
	 * @param port Client port to connect to
	 */
	private void openDataConnectionActive(String ipAddress, int port)
	{
		try
		{
			dataConnection = new Socket(ipAddress, port);
			dataOutWriter = new PrintWriter(dataConnection.getOutputStream(), true);
			debugOut ("Data connection - Active Mode - established");
		} catch (IOException e)
		{
			debugOut ("Could not connect to client data socket");
//~			e.printStackTrace();
		}
	}
	/**
	 * Close previously established data connection sockets and streams
	 */
	/**
	 * Close previously established data connection sockets and streams
	 */
	private void closeDataConnection()
	{
		// Refs #1: Close each resource independently so dataSocket never leaks on error
		if (dataOutWriter != null)
		{
			try { dataOutWriter.close(); } catch (Exception ignored) {}
			dataOutWriter = null;
		}
		if (dataConnection != null)
		{
			try { dataConnection.close(); } catch (Exception ignored) {}
			dataConnection = null;
		}
		if (dataSocket != null)
		{
			try { dataSocket.close(); } catch (Exception ignored) {}
			dataSocket = null;
		}
		debugOut ("Data connection was closed");
	}
	/**
	 * Handler for USER command.
	 * User identifies the client.
	 * @param username Username entered by the user
	 */
	private void handleUser(String username)
	{
		if (currentUserStatus == userStatus.LOGGEDIN)
		{
			sendMsgToClient("530 User already logged in");
			return;
		}
		if (!username.toLowerCase().equals(validUser))
		{
			sendMsgToClient("530 Unknown user");
			return;
		}
		sendMsgToClient("331 User name ok, need password");
		currentUserStatus = userStatus.ENTEREDUSERNAME;
	}//_handleUser
	/**
	 * Handler for PASS command.
	 * PASS receives the user password and checks if it's valid.
	 * @param password Password entered by the user
	 */
	private void handlePass(String password)
	{
		// User has entered a valid username and password is correct
		if (currentUserStatus == userStatus.ENTEREDUSERNAME && password.equals(validPassword))
		{
			currentUserStatus = userStatus.LOGGEDIN;
			sendMsgToClient("230 User logged in successfully");
		}
		// User is already logged in
		else if (currentUserStatus == userStatus.LOGGEDIN)
		{
			sendMsgToClient("530 User already logged in");
		}
		// Wrong password
		else
		{
			sendMsgToClient("530 Wrong Password");
		}
	}
	/**
	 * Handler for CWD (change working directory) command.
	 * @param args New directory to be set to current
	 */
	// -humpty: newpath is treated relative to the current directory, unless..
	// 			any path that starts with slash is treated relative to root
	//			root never changes and is used to limit the path

	private void handleCwd(String args)
	{
		String newpath = currDirectory;				// start from the current directory

													// cut off the last slash
		if (newpath.endsWith("/")) newpath=newpath.substring(0,newpath.length()-1);

		if (args.equals(".."))						// go one level up (cd ..) from current dir
		{
			int ind = newpath.lastIndexOf("/");
			if (ind >= 0)
			{
				newpath = newpath.substring(0, ind+1);	// cut off last dir but keep trailing slash
			}
		}
		// if argument is anything else (cd . or empty path does nothing)
		else if ((args != null) && (!args.equals(".")) && (args.length()>0) )
		{

			if (args.charAt(0) == '/')				// if path does starts with slash
				newpath = args;						// then treat as relative to our root
			else									// else it is relative to current dir
				newpath = newpath + "/" + args;		// 		so just append path to it
		}

													// our newpath always starts and ends with a slash
		if (!newpath.endsWith("/")) newpath+="/";


		File f = new File(root+newpath);			// get a File using complete path

		if (f.exists() && f.isDirectory())			// check if path exists and is a directory
		{
			currDirectory = newpath;				// update the current dir
			sendMsgToClient("250 The current directory has been changed to " + currDirectory);
		}
		else
		{
			sendMsgToClient("550 Requested action not taken. Dir error > "+f.toString());
			if (!f.exists()) debugOut ("Dir error > "+f.toString());
			if (!f.isDirectory()) debugOut ("Not Dir");
//~			debugOut ("root    > "+root);
//~			debugOut ("newpath > "+newpath);
		}
	}//_handleCwd
	/**
	 * Handler for LIST (detailed List) command.
	 * Lists the directory content in linux 'ls' format
	 * @param args The directory or filename to be listed
	 */
	private void handleList(String args)				// empty arg implies current directory
	{
		if (dataConnection == null || dataConnection.isClosed())
		{
			sendMsgToClient("425 No data connection was established.");
			debugOut ("LIST> No data connection was established.");
		}
		else
		{
			String[] dirContent = listHelper(args, listType.DETAILED);

			if (dirContent == null)
			{
				sendMsgToClient("550 File or Dir does not exist > "+args);
				debugOut ("LIST> File or Dir does not exist");
			}
			else								// send the list to the client
			{
				sendMsgToClient("125 Opening ASCII mode data connection for file list.");
				for (int i = 0; i < dirContent.length; i++)
				{
					sendDataMsgToClient(dirContent[i]);
				}
				sendMsgToClient("226 Transfer complete.");
				closeDataConnection();
			}
		}
	}//_handleList
	/**
	 * Handler for NLST (Named List) command.
	 * Lists the directory content in a short format (names only)
	 * @param args The directory to be listed
	 */
	private void handleNlst(String args)				// emtpy arg implies current directory
	{													// arg MUST be a directory or empty
		if (dataConnection == null || dataConnection.isClosed())
		{
			sendMsgToClient("425 No data connection was established");
		}
		else
		{
			String[] dirContent = listHelper(args, listType.NO_DETAIL);

			if (dirContent == null)
			{
				sendMsgToClient("550 Dir does not exist > "+args);
				debugOut ("NLST> Dir does not exist");
			}
			else								// send the list to the client
			{
				sendMsgToClient("125 Opening ASCII mode data connection for file list.");

				for (int i = 0; i < dirContent.length; i++)
				{
					sendDataMsgToClient(dirContent[i]);
				}

				sendMsgToClient("226 Transfer complete.");
				closeDataConnection();
			}
		}
	}//_handleNlst
	/**
	 * A helper for the LIST and NLST commands. The directory name is obtained by
	 * appending "args" to the current directory. NLST does not accept a filename.
	 * @param args The directory or file to list
	 * @return an array containing names of files in a directory. If the given
	 * name is that of a file for LIST, then return an array containing only one element
	 * (the file). If the file or directory does not exist, return nul.
	 */
	private String[] listHelper(String name, listType mode)
	{
											// mode: DETAILED  => for LIST dir or filename
											//       NO_DETAIL => for NLST dir

		String[] result= {"error"};			// default one-element array to return
		ArrayList<String> build = new ArrayList<String>();	// the list to build

		String line = "";									// the current build line
		String isDir = "d";
		String isFile = "-";
		String isType = isFile;								// file type (dir d or file -)
		String permString ="---------";						// user permissions e.g rw-rw-r--
		String hLinks ="  1";								// no.of hard links e.g 2
		String owner ="user    ";							// owner e.g userfoo
		String group ="group   ";							// group e.g groupfoo
		String size ="      0";								// file size
		String date ="Mar 28 01:12";						// date and time (last modified)
		String fname = "error";								// file name

		// Construct the path of the directory (name)
		String filepath = currDirectory;					// start from current diectory, this is
															// this is the default if name is empty
		if (name == null) name="";
		if (name.startsWith ("/")) name=name.substring(1);	// cut off leading slash (works even for a single '/')

		filepath = filepath + name;						// this could be a dir or a file

		// Get a File object, and see if the name we got exists.
		File f = new File(root+filepath);

		if (!f.exists()) return null;				// not a file nor directory

		if (f.isFile())							// it's just a single file
		{
//~			debugOut ("listHelper > isFile");
			if (mode == listType.NO_DETAIL) return null;	// NLST does not accept a file

			String[] oneFile = new String[1];	// return a 1 entry array for LIST
			result[0] = f.getName();
			return result;
		}

		if (f.isDirectory())
		{
//~			debugOut ("listHelper > isDir");
			if (mode == listType.NO_DETAIL)			// for NLST
			{
				return f.list();					// string array - simplest way to get directory list
			}
													// else for LIST
			File[] files = f.listFiles();			// file array - for more details
//~			debugOut ("listHelper > files length="+files.length);

			Date dNow = new Date();
			for (File file : files)
			{
//~				debugOut (">"+file.getName());
//~				build.add ("----------   1 user     group      11430 Dec 03 2020  ftpServer.jar");

				if (file.isFile())	isType = isFile;	// get type dir or file
				else				isType = isDir;
														// get file size (bytes)
				size = String.format("%7d",((int)file.length())%10000000);
														// get date	e.g Nov 01 2020
				String dateformat = "MMM dd HH:mm";
				Date dMod = new Date(file.lastModified());
				if (dNow.after(new Date((dMod.getTime() + 15552000000l))))
					dateformat = "MMM dd yyyy ";		// older than 180 days
				date = new SimpleDateFormat(dateformat,Locale.US).format (dMod);

				fname = file.getName();					// get file name
														// build an 'ls -l' type of line
				build.add	(isType + permString+" "+hLinks+" "+owner+" "+group+
							" "+size+" "+date+" "+fname
							);
			}
			if (build.size()<1) result = new String[0];	// return an emtpy array if there are zero files
			else result = build.toArray(result);		// convert arraylist to array
			return result;
		}//_if dir
		return null;					// neither a directory nor a file
	}//_listHelper
	/**
	 * Handler for the PORT command.
	 * The client issues a PORT command to the server in active mode, so the
	 * server can open a data connection to the client through the given address
	 * and port number.
	 * @param args The first four segments (separated by comma) are the IP address.
	 *        The last two segments encode the port number (port = seg1*256 + seg2)
	 */
	private void handlePort(String args)
	{
		// Extract IP address and port number from arguments
		String[] stringSplit = args.split(",");
		String hostName = stringSplit[0] + "." + stringSplit[1] + "." +
				stringSplit[2] + "." + stringSplit[3];

		int p = Integer.parseInt(stringSplit[4])*256 + Integer.parseInt(stringSplit[5]);

		// Initiate data connection to client
		openDataConnectionActive(hostName, p);
		sendMsgToClient("200 Command OK");
	}
	/**
	 * Handler for PWD (Print working directory) command.
	 * Returns the path of the current directory back to the client.
	 */
	private void handlePwd()
	{
		debugOut ("PWD > \""+ currDirectory + "\"");
		sendMsgToClient("257 \"" + currDirectory + "\"");
	}
	/**
	 * Handler for PASV command which initiates the passive mode.
	 * In passive mode the client initiates the data connection to the server.
	 * In active mode the server initiates the data connection to the client.
	 */
	private void handlePasv()
	{
		String myIP = Server.myIP;					// get the IP saved in server class

		if (myIP == "")								// failed
		{
			sendMsgToClient("425 Can't open data connection.");
//~			sendMsgToClient("451 Requested action aborted. Local error in processing.");
		 return;
		}
											// build a normal PASV reply msg
		String split[] = myIP.split("\\.");
		int p1 = dataPort/256;
		int p2 = dataPort%256;
		String msg =
					"227 Entering Passive Mode ("
					+ split[0] +"," + split[1] + "," + split[2] + ","
					+ split[3] + "," + p1 + "," + p2 +")";

//~		debugOut (msg);
//~		sendMsgToClient(msg);						// don't send yet, we might miss the connection

		if (!openDataConnectionPassive(dataPort, msg))		// send the msg inside this function
			debugOut ("PASV> Can't open data connection.");
	}//_handlePasv
	/**
	 * Handler for EPSV command which initiates extended passive mode.
	 * Similar to PASV but for newer clients (IPv6 support is possible but not implemented here).
	 */
	private void handleEpsv()
	{
												// format for EPSV IPv4.	(IPv6 not supported)
		String msg = "229 Entering Extended Passive Mode (|||" + dataPort + "|)";
//~		debugOut (msg);
//~		sendMsgToClient(msg);							// don't send yet, we might miss connection
		if (!openDataConnectionPassive(dataPort, msg))	// send the msg inside this function
			debugOut ("EPSV> Can't open data connection.");
	}
	/**
	 * Handler for the QUIT command.
	 */
	private void handleQuit()
	{
		sendMsgToClient("221 Closing connection");
		quitCommandLoop = true;
	}

	private void handleSyst()
	{
		sendMsgToClient("215 UNIX");
	}
	/**
	 * Handler for the FEAT (features) command.
	 * Feat transmits the abilities/features of the server to the client.
	 * Needed for some ftp clients.
	 * This is just a dummy message to satisfy clients, no real feature information included.
	 */
	private void handleFeat()
	{
		sendMsgToClient("211-Extensions supported:");
		sendMsgToClient(" UTF8");				// must begin with a space
		sendMsgToClient("211 END");
	}
	/**
	 * Refs #1: Resolve absolute (starting with '/') or relative paths against server root.
	 */
	private File resolvePath(String path)
	{
		if (path.startsWith("/"))
			return new File(root + path);
		else
			return new File(root + currDirectory + path);
	}

	/**
	 * Refs #1: Handler for SIZE command (used by GVFS/Nautilus to probe existing files).
	 */
	private void handleSize(String file)
	{
		if (file == null || file.equals(""))
		{
			sendMsgToClient("550 SIZE> Invalid file name");
			return;
		}
		File f = resolvePath(file);
		if (!f.exists() || !f.isFile())
		{
			sendMsgToClient("550 Could not get file size.");
			return;
		}
		sendMsgToClient("213 " + f.length());
	}

	/**
	 * Refs #1: Handler for MDTM command (file modification time).
	 */
	private void handleMdtm(String file)
	{
		if (file == null || file.equals(""))
		{
			sendMsgToClient("550 MDTM> Invalid file name");
			return;
		}
		File f = resolvePath(file);
		if (!f.exists() || !f.isFile())
		{
			sendMsgToClient("550 File unavailable.");
			return;
		}
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss", Locale.US);
		sendMsgToClient("213 " + sdf.format(new Date(f.lastModified())));
	}
	/**
	 * Handler for the MKD (make directory) command.
	 * Creates a new directory on the server.
	 * @param args Directory name
	 */
	private void handleMkd(String dir)
	{
		String filepath = "";
		String msg = "550 MKD> Internal Error";			// should never happen

		if (dir == null)
		{
			sendMsgToClient("550 MKD> Internal Error > null Dir name.");
			return;
		}

//~		// Allow only alphanumeric characters
//~		if (args != null && args.matches("^[a-zA-Z0-9]+$"))
		// -humpty allow almost any name for now..

		if (dir.startsWith ("/"))				// if it starts with a slash
		{
			filepath = dir;						// treat relative to root
			dir = dir.substring(1);				// cut off the slash for following name check
		}
		else
		{										// does not start with a slash,
			filepath = currDirectory + dir;		// so treat relative to current directory
		}
												// some obvious names that are not allowed
		if (dir.equals("") || dir.equals(".") || dir.equals("..") || dir.equals("/"))
		{
			msg="550 MKD> Invalid Dir name > "+dir;
			sendMsgToClient(msg);
			return;
		}
		File d = new File(root + filepath);
		try
		{
			if ( d.mkdir() )
			{
				msg="250 Directory successfully created";
			}
			else
			{
				msg="550 MKD> Failed to remove directory > "+d.toString();
			}
		}
		catch (Exception e)
		{
			msg="550 MKD> Could not remove directory > "+d.toString();
		}
		sendMsgToClient(msg);
	}//_handleMkd
	/**
	 * Handler for RMD (remove directory) command.
	 * Removes a directory.
	 * @param dir directory to be deleted.
	 */
	private void handleRmd(String dir)
	{
		String filepath = "";
		String msg = "550 RMD> Internal Error";			// should never happen

		if (dir == null)
		{
			sendMsgToClient("550 RM> Internal Error > null Dir name.");
			return;
		}
//~		// Allow only alphanumeric characters
//~		if (args != null && args.matches("^[a-zA-Z0-9]+$"))
		// -humpty allow almost any name for now..
		if (dir.startsWith ("/"))				// if it starts with a slash
		{
			filepath = dir;						// treat relative to root
			dir = dir.substring(1);				// cut off the slash for following name check
		}
		else
		{										// does not start with a slash,
			filepath = currDirectory + dir;		// so treat relative to current directory
		}
												// some obvious names that are not allowed
		if (dir.equals("") || dir.equals(".") || dir.equals("..") || dir.equals("/"))
		{
			sendMsgToClient ("550 RMD> Invalid Dir name > "+dir);
			return;
		}
		File d = new File(root + filepath);
		if (!d.exists() || !d.isDirectory())			// check if path exists and is a directory
		{
			sendMsgToClient ("550 RMD> Cannot find Dir for delete > "+dir);
			return;
		}
		try
		{
			if ( d.delete() )
			{
				msg="250 Directory successfully removed";
			}
			else
			{
				msg="550 RMD> Failed to remove directory > "+d.toString();
			}
		}
		catch (Exception e)
		{
			msg="550 RMD> Could not remove directory > "+d.toString();
		}
		sendMsgToClient(msg);
	}//_handleRmd
	/**
	 * Handler for DELE (delete file) command.
	 * Deletes a file in the current directory	// -humpty OR from root if startswith slash
	 * @param file to be deleted.
	 */
	private void handleDele(String file)
	{
		String filepath = "";
		String msg = "550 DELE> Internal Error";			// should never happen

		if (file == null)
		{
			sendMsgToClient("550 DELE> Internal Error > null file name.");
			return;
		}
//~		// Allow only alphanumeric characters
//~		if (args != null && args.matches("^[a-zA-Z0-9]+$"))
		// -humpty allow almost any name for now..
		if (file.startsWith ("/"))				// if it starts with a slash
		{
			filepath = file;					// treat relative to root
			file = file.substring(1);			// cut off the slash for following name check
		}
		else
		{										// does not start with a slash,
			filepath = currDirectory + file;	// so treat relative to current directory
		}
												// some obvious names that are not allowed
		if (file.equals("") || file.equals(".") || file.equals("..") || file.equals("/"))
		{
			sendMsgToClient ("550 DELE> Invalid file name > "+file);
			return;
		}
		File f = new File(root + filepath);
		if (!f.exists() || !f.isFile())			// check if path exists and is a file
		{
			sendMsgToClient ("550 DELE> Cannot find file for delete > "+filepath);
			return;
		}
		try
		{
			if ( f.delete() )
			{
				msg="250 Directory successfully removed";
			}
			else
			{
				msg="550 RMD> Failed to remove directory > "+f.toString();
			}
		}
		catch (Exception e)
		{
			msg="550 RMD> Could not remove directory > "+f.toString();
		}
		sendMsgToClient(msg);
	}//_handleDele
	/** -humpty
	 * Handler for RNFR (rename from path) command.
	 * Holds a path in the current directory or from root if startswith slash
	 * @param file to be renamed.
	 */
	private void handleRnFr(String file)
	{
		String filepath = "";
		String msg = "550 RNFR> Internal Error";			// should never happen

		if (file == null)
		{
			sendMsgToClient("550 RNFR> Internal Error > null file name.");
			return;
		}
//~		// Allow only alphanumeric characters
//~		if (args != null && args.matches("^[a-zA-Z0-9]+$"))
		// -humpty allow almost any name for now..
		if (file.startsWith ("/"))				// if it starts with a slash
		{
			filepath = file;					// treat relative to root
			file = file.substring(1);			// cut off the slash for following name check
		}
		else
		{										// does not start with a slash,
			filepath = currDirectory + file;	// so treat relative to current directory
		}
												// some obvious names that are not allowed
		if (file.equals("") || file.equals(".") || file.equals("..") || file.equals("/"))
		{
			sendMsgToClient ("550 RNFR> Invalid file name > "+file);
			return;
		}
		File f = new File(root + filepath);
		if (!f.exists())						// check if path exists
		{
			sendMsgToClient ("550 RNFR> Cannot find path > "+filepath);
			return;
		}
		this.renameFrom = f;					// hold this path
		msg="350 waiting for file rename TO";
		sendMsgToClient(msg);
	}//_handleRnFr
	/** -humpty
	 * Handler for RNTO (rename to file) command.
	 * Renames a file in the current directory or from root if startswith slash
	 * Will not rename to a file that already exists
	 * @param filename to rename.
	 */
	private void handleRnTo(String file)
	{
		String filepath = "";
		String msg = "550 RNTO> Internal Error";			// should never happen

		if (this.renameFrom == null)			// check there was a valid RnFr
		{
			sendMsgToClient ("550 RNTO> Invalid rename FROM ");
			return;
		}
		if (file == null)
		{
			sendMsgToClient("550 RNTO> Internal Error > null file name.");
			return;
		}
//~		// Allow only alphanumeric characters
//~		if (args != null && args.matches("^[a-zA-Z0-9]+$"))
		// -humpty allow almost any name for now..
		if (file.startsWith ("/"))				// if it starts with a slash
		{
			filepath = file;					// treat relative to root
			file = file.substring(1);			// cut off the slash for following name check
		}
		else
		{										// does not start with a slash,
			filepath = currDirectory + file;	// so treat relative to current directory
		}
												// some obvious names that are not allowed
		if (file.equals("") || file.equals(".") || file.equals("..") || file.equals("/"))
		{
			sendMsgToClient ("550 RNTO> Invalid path name > "+file);
			return;
		}
		File f = new File(root + filepath);
		if (f.exists())							// check that path does not already exist
		{
			sendMsgToClient ("550 RNTO> Cannot rename TO > "+filepath);
			return;
		}
		try
		{
			if ( (this.renameFrom).renameTo(f) )
			{
				msg="250 renamed to "+f.toString();
				this.renameFrom = null;					// reset RnFr if success
			}
			else
			{
				msg="550 RNTO> Failed to rename > "+this.renameFrom.toString();
			}
		}
		catch (Exception e)
		{
			msg="550 RNTO> Error renaming > "+this.renameFrom.toString();
		}
		sendMsgToClient(msg);
	}//_handleRnTo
	/**
	 * Handler for the TYPE command.
	 * The type command sets the transfer mode to either binary or ascii mode
	 * @param mode Transfer mode: "a" for Ascii. "i" for image/binary.
	 */
	private void handleType(String mode)
	{
		if(mode.toUpperCase().equals("A"))
		{
			transferMode = transferType.ASCII;
			sendMsgToClient("200 OK");
		}
		else if(mode.toUpperCase().equals("I"))
		{
			transferMode = transferType.BINARY;
			sendMsgToClient("200 OK");
		}
		else
			sendMsgToClient("504 Not OK");;
	}
	/**
	 * Handler for the RETR (retrieve) command.
	 * Retrieve transfers a file from the ftp server to the client.
	 * @param file The file to transfer to the user
	 */
	private void handleRetr(String file)
	{
		boolean failed = false;					// assume all ok

		if (file == null)
		{
			sendMsgToClient("550 RETR> Internal Error > null file name.");
			closeDataConnection();
			return;
		}
												// some obvious names that are not allowed
		if (file.equals("") || file.equals(".") || file.equals("..") || file.equals("/"))
		{
			sendMsgToClient ("550 RETR> Invalid file name > "+file);
			closeDataConnection();
			return;
		}

		File f = resolvePath(file); // Refs #1: Support full paths (e.g., STOR /basica/data/file)

		if(!f.exists())
		{
			sendMsgToClient ("550 RETR File does not exist> "+f.toString());
			closeDataConnection();
			return;
		}
		// Binary mode
		if (transferMode == transferType.BINARY)
		{
			BufferedOutputStream fout = null;
			BufferedInputStream fin = null;

			sendMsgToClient("150 Opening binary mode data connection for requested file " + f.getName());

			try
			{
				//create streams
				fout = new BufferedOutputStream(dataConnection.getOutputStream());
				fin = new BufferedInputStream(new FileInputStream(f));
			}
			catch (Exception e)
			{
				sendMsgToClient("451 Requested action aborted. Could not create file streams.");
				closeDataConnection();
				return;
			}
			debugOut ("File Send Start: " + f.getName());

			// write file with buffer
			byte[] buf = new byte[1024];
			int l = 0;
			try
			{
				while ((l = fin.read(buf,0,1024)) != -1)
				{
					fout.write(buf,0,l);
				}
			}
			catch (IOException e)
			{
				sendMsgToClient("451 Requested action aborted. read/write error.");
				failed = true;
//~				e.printStackTrace();
			}	// drop through to close
			//close streams
			try
			{
				fin.close();
				fout.close();
			}
			catch (IOException e)
			{
				if (!failed)			// if no msg was already sent, send this failure
				{
					sendMsgToClient("451 Requested action aborted. could not close streams.");
					failed = true;
				}
//~				e.printStackTrace();
			}
			finally
			{
				if (failed)
				{
					closeDataConnection();
					return;								// return immediately
				}
			}
		}//_if_binary
		else // ASCII mode
		{
			sendMsgToClient("150 Opening ASCII mode data connection for requested file " + f.getName());

			BufferedReader rin = null;
			PrintWriter rout = null;

			try
			{
				rin = new BufferedReader(new FileReader(f));
				rout = new PrintWriter(dataConnection.getOutputStream(),true);

			}
			catch (IOException e)
			{
				sendMsgToClient("451 Requested action aborted. Could not create file streams.");
				closeDataConnection();
				return;
			}
			String s;
			try
			{
				while((s = rin.readLine()) != null)
				{
					rout.println(s);
				}
			}
			catch (IOException e)
			{
				sendMsgToClient("451 Requested action aborted. read/write error.");
				failed = true;
//~				e.printStackTrace();
			}	// drop through to close

			//close streams
			try
			{
				rout.close();
				rin.close();
			}
			catch (IOException e)
			{
				if (!failed)			// if no msg was already sent, send this failure
				{
					sendMsgToClient("451 Requested action aborted. could not close streams.");
					failed = true;
				}
//~				e.printStackTrace();
			}
			finally
			{
				if (failed)
				{
					closeDataConnection();
					return;								// return immediately
				}
			}
		}//_else_ascii
														// success
		sendMsgToClient("226 File transfer successful. Closing data connection.");
		closeDataConnection();
	}//_handleRetr
	/**
	 * Handler for STOR (Store) command.
	 * Store receives a file from the client and saves it to the ftp server.
	 * @param file The file that the user wants to store on the server
	 */
	private void handleStor(String file)
	{
		boolean failed = false;					// assume all ok

		if (file == null)
		{
			sendMsgToClient("550 STOR> Internal Error > null file name.");
			closeDataConnection();
			return;
		}
												// some obvious names that are not allowed
		if (file.equals("") || file.equals(".") || file.equals("..") || file.equals("/"))
		{
			sendMsgToClient ("550 STOR> Invalid file name > "+file);
			closeDataConnection();
			return;
		}

		File f = resolvePath(file); // Refs #1: Support full paths (e.g., STOR /basica/data/file)

//~		if(f.exists())
//~		{
//~			sendMsgToClient("550 File already exists");
//~		}								// -humpty: don't reject. rfc959 accepts a STOR,
										//			even if the file already exists, it will be overwritten.
		// Binary mode
		if (transferMode == transferType.BINARY)
		{
			BufferedOutputStream fout = null;
			BufferedInputStream fin = null;

			sendMsgToClient("150 Opening binary mode data connection for requested file " + f.getName());
			try
			{
				// create streams
				fout = new BufferedOutputStream(new FileOutputStream(f));
				fin = new BufferedInputStream(dataConnection.getInputStream());
			}
			catch (Exception e)
			{
				sendMsgToClient("451 Requested action aborted. Could not create file streams.");
				closeDataConnection();
				return;
			}
			debugOut ("File Receive Start: " + f.getName());

			// write file with buffer
			byte[] buf = new byte[1024];
			int l = 0;
			try
			{
				while ((l = fin.read(buf,0,1024)) != -1)
				{
					fout.write(buf,0,l);
				}
			}
			catch (IOException e)
			{
				sendMsgToClient("451 Requested action aborted. read/write error.");
				failed = true;
//~				e.printStackTrace();
			}	// drop through to close
			//close streams
			try
			{
				fout.flush(); // Refs #1: Flush buffered bytes before closing stream
				fin.close();
				fout.close();
			}
			catch (IOException e)
			{
				if (!failed)			// if no msg was already sent, send this failure
				{
					sendMsgToClient("451 Requested action aborted. could not close streams.");
					failed = true;
				}
//~				e.printStackTrace();
			}
			finally
			{
				if (failed)
				{
					closeDataConnection();
					return;								// return immediately
				}
			}
		}//_binary
		else // ASCII mode
		{
			sendMsgToClient("150 Opening ASCII mode data connection for requested file " + f.getName());

			BufferedReader rin = null;
			PrintWriter rout = null;

			try
			{
				rin = new BufferedReader(new InputStreamReader(dataConnection.getInputStream()));
				rout = new PrintWriter(new FileOutputStream(f),true);

			}
			catch (IOException e)
			{
				sendMsgToClient("451 Requested action aborted. Could not create file streams.");
				closeDataConnection();
				return;							// return immediately
			}
			String s;
			try
			{
				while((s = rin.readLine()) != null)
				{
					rout.println(s);
				}
			}
			catch (IOException e)
			{
				sendMsgToClient("451 Requested action aborted. read/write error.");
				failed = true;
//~				e.printStackTrace();
			}	// drop through to close
			try
			{
				rout.close();
				rin.close();
			}
			catch (IOException e)
			{
				if (!failed)			// if no msg was already sent, send this failure
				{
					sendMsgToClient("451 Requested action aborted. could not close streams.");
					failed = true;
				}
//~				e.printStackTrace();
			}
			finally
			{
				if (failed)
				{
					closeDataConnection();
					return;								// return immediately
				}
			}
		}//_else_ascii
		sendMsgToClient("226 File transfer successful. Closing data connection.");
		closeDataConnection();
	}//_handleStor
	/**
	 * Helper method to parse the arguments of the EXXX commands (e.g. EPRT).
	 * EXXX commands are newer and support IPv6 (not supported here). The arguments
	 * get translated back to a "regular" argument.
	 * @param extArg The extended argument
	 * @return The regular argument
	 */
	private String parseExtendedArguments(String extArg)
	{
		String[] splitArgs = extArg.split("\\|");
		String ipAddress = splitArgs[2].replace('.', ',');
		int port = Integer.parseInt(splitArgs[3]);
		int p1 = port/256;
		int p2 = port%256;

		return ipAddress + "," + p1 + "," + p2;
	}
	/**
	 * Debug output to the console. Also includes the Thread ID for better readability.
	 * @param msg Debug message
	 */
	private void debugOut (String msg)
	{
		if (Server.debugMode)
		{
			System.out.println("Worker Thread " + this.getId() + ": " + msg);
		}
	}
}//_Worker
