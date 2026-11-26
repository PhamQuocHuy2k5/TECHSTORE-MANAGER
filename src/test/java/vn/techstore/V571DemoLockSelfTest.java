package vn.techstore;
import java.lang.reflect.Proxy;
import java.sql.*;
import java.util.*;
public final class V571DemoLockSelfTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static void run(int rc,boolean auto,boolean nullResult) throws Exception {
        Map<Integer,Object> parameters=new HashMap<>();boolean[] closed={false},called={false};
        CallableStatement stmt=(CallableStatement)Proxy.newProxyInstance(V571DemoLockSelfTest.class.getClassLoader(),new Class[]{CallableStatement.class},(obj,m,args)->switch(m.getName()){
            case "registerOutParameter","setString","setInt"->{parameters.put((Integer)args[0],args[1]);yield null;}
            case "setQueryTimeout"->{check((Integer)args[0]==75,"timeout");yield null;}
            case "execute"->false;case "getInt"->rc;case "wasNull"->nullResult;
            case "close"->{closed[0]=true;yield null;}default->throw new UnsupportedOperationException(m.getName());});
        Connection c=(Connection)Proxy.newProxyInstance(V571DemoLockSelfTest.class.getClassLoader(),new Class[]{Connection.class},(obj,m,args)->switch(m.getName()){
            case "getAutoCommit"->auto;case "prepareCall"->{called[0]=true;check(args[0].equals("{? = call sys.sp_getapplock(?,?,?,?,?)}"),"procedure");yield stmt;}default->throw new UnsupportedOperationException(m.getName());});
        boolean pass=auto&&!nullResult&&rc>=0;
        try{Demo2026Seeder.acquireDemoLock(c);check(pass,"must reject failure");}
        catch(SQLException e){check(!pass,"unexpected failure");if(auto&&!nullResult)check(e.getErrorCode()==rc,"return code preserved");}
        check(called[0]==auto,"acquire only before transaction");
        if(auto){check(closed[0],"close statement");check(parameters.equals(Map.of(1,Types.INTEGER,2,"TechStoreDemo2026",3,"Exclusive",4,"Session",5,60000,6,"public")),"session locking parameters");}
        System.out.println("PASS mocked JDBC: rc="+rc+", auto="+auto+", null="+nullResult);
    }
    public static void main(String[] args)throws Exception{for(int rc:new int[]{0,1,-1,-2,-3,-999,-7})run(rc,true,false);run(0,false,false);run(0,true,true);System.out.println("9/9 mocked JDBC cases PASS (not live SQL)");}
}
