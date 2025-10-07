package com.example.myapplication;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;



public class View_images extends AppCompatActivity implements AdapterView.OnItemClickListener{
    SharedPreferences sh;
    ListView lv;
    ArrayList<String> date,rid,img;
    String iid;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_images);
        lv=(ListView)findViewById(R.id.lv);
        sh= PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        String url ="http://"+sh.getString("ip", "") + ":5000/view_image";
        RequestQueue queue = Volley.newRequestQueue(View_images.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                // Display the response string.
                Log.d("+++++++++++++++++",response);
                try {

                    JSONArray ar=new JSONArray(response);
                    date= new ArrayList<>();
                    rid= new ArrayList<>();
                    img= new ArrayList<>();

                    for(int i=0;i<ar.length();i++)
                    {
                        JSONObject jo=ar.getJSONObject(i);
                        date.add(jo.getString("date")+""+jo.getString("time"));
                        rid.add(jo.getString("notif_id"));
                        img.add(jo.getString("image"));


                    }
                    lv.setAdapter(new Custom2(View_images.this, date, img));
                    lv.setOnItemClickListener((AdapterView.OnItemClickListener) View_images.this);

                } catch (Exception e) {
                    Log.d("=========", e.toString());
                }


            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(View_images.this, "err"+error, Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("lid",sh.getString("lid",""));
                return params;
            }
        };
        queue.add(stringRequest);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        iid=rid.get(position);
        AlertDialog.Builder ald = new AlertDialog.Builder(View_images.this);
        ald.setTitle("FORWARD?")
                .setPositiveButton(" YES   ", new DialogInterface.OnClickListener() {


                            @Override
                            public void onClick(DialogInterface arg0, int arg1) {
                                // Instantiate the RequestQueue.
                                RequestQueue queue = Volley.newRequestQueue(View_images.this);
                                String url = "http://" + sh.getString("ip", "") + ":5000/add_notif";

                                // Request a string response from the provided URL.
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        // Display the response string.
                                        Log.d("+++++++++++++++++", response);
                                        try {
                                            JSONObject json = new JSONObject(response);
                                            String res = json.getString("result");
                                            if (res.equalsIgnoreCase("success")) {
                                                Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_LONG).show();
                                                startActivity(new Intent(getApplicationContext(), View_images.class));

                                            } else {
                                                Toast.makeText(getApplicationContext(), "Failed", Toast.LENGTH_LONG).show();


                                            }
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }


                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {

                                        Toast.makeText(getApplicationContext(), "Error", Toast.LENGTH_LONG).show();
                                    }
                                }) {
                                    @Override
                                    protected Map<String, String> getParams() {
                                        Map<String, String> params = new HashMap<String, String>();
                                        params.put("iid",iid);

                                        return params;
                                    }
                                };
                                // Add the request to the RequestQueue.
                                queue.add(stringRequest);

                            }
                        })
                                .setNegativeButton(" NO  ", new DialogInterface.OnClickListener() {

                                    @Override
                                    public void onClick(DialogInterface arg0, int arg1) {

                                        Intent in = new Intent(getApplicationContext(), View_images.class);



                                        startActivity(in);
                                    }
                                });



                        AlertDialog al = ald.create();
                        al.show();
    }
}














































