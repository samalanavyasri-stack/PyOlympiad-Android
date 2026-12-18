package com.pyolympiad.mobile;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import android.webkit.*;
import androidx.webkit.WebViewAssetLoader;
public class MainActivity extends Activity {
 private WebView web;
 private Uri currentFile;
 private String pendingCode="";
 private static final int OPEN=101, SAVE_AS=102;
 @Override public void onCreate(Bundle state) {
 super.onCreate(state);
 web=new WebView(this); setContentView(web);
 WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
 web.setWebViewClient(new WebViewClient(){
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !r.getUrl().toString().startsWith("https://appassets.androidplatform.net/assets/");}
 });
 web.setWebChromeClient(new WebChromeClient());
 web.addJavascriptInterface(new FileActions(), "AndroidFiles");
 web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
 }
 private void notifyEditor(String event,String name,String code) {
  web.evaluateJavascript("window.fileResult("+JSONObject.quote(event)+","+JSONObject.quote(name)+","+JSONObject.quote(code)+")",null);
 }
 private String filename(Uri uri) {
  try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
   if(c!=null&&c.moveToFirst())return c.getString(0);
  }catch(Exception ignored){}
  return "main.py";
 }
 private void writeFile(Uri uri,String code) throws IOException {
  try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
   if(out==null)throw new IOException("Cannot open file");
   out.write(code.getBytes(StandardCharsets.UTF_8));
  }
 }
 private void createFile(String name) {
  Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
  i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/plain");
  i.putExtra(Intent.EXTRA_TITLE,name.endsWith(".py")?name:name+".py");
  startActivityForResult(i,SAVE_AS);
 }
 private class FileActions {
  @JavascriptInterface public void open(){runOnUiThread(()->{
   Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,OPEN);
  });}
  @JavascriptInterface public void save(String code,String name,boolean asNew){runOnUiThread(()->{
   pendingCode=code;
   try{if(asNew||currentFile==null){createFile(name);return;}writeFile(currentFile,code);notifyEditor("saved",filename(currentFile),"");}
   catch(Exception e){notifyEditor("error","","Could not save: "+e.getMessage());}
  });}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(result!=RESULT_OK||data==null||data.getData()==null)return;
  Uri uri=data.getData();
  try{
   if(request==OPEN){
    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
    try(InputStream in=getContentResolver().openInputStream(uri)){
     if(in==null)throw new IOException("Cannot read file");
     byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){bytes.write(buf,0,n);if(bytes.size()>2097152)throw new IOException("File exceeds 2 MB");}
    }
    currentFile=uri;notifyEditor("opened",filename(uri),new String(bytes.toByteArray(),StandardCharsets.UTF_8));
   }else if(request==SAVE_AS){writeFile(uri,pendingCode);currentFile=uri;notifyEditor("saved",filename(uri),"");}
  }catch(Exception e){notifyEditor("error","","File error: "+e.getMessage());}
 }
 @Override protected void onDestroy(){if(web!=null)web.destroy();super.onDestroy();}
}