package com.example.studdybuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Account_Settings extends AppCompatActivity {

    Button set_location_btn;
    Button del_acc_btn;
    Button change_courses;
    ProgressBar progBar;

    //for updating username
    ImageButton btn_update;
    EditText edit_username_input;
    DatabaseReference rootDatabaseRef;
    SharedPreferences shpref;
    ImageView profilePicture_update;
    Uri imagePath;


    TextView userEmail;
    TextView changePassword;
    TextView userName;

    FirebaseAuth fAuth;
    FirebaseUser fUser;

    @SuppressLint("ResourceType")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_settings);

        set_location_btn = findViewById(R.id.set_location);
        del_acc_btn = findViewById(R.id.del_acc);
        progBar = findViewById(R.id.progressBar);
        userEmail = findViewById(R.id.loginEmail);
        changePassword = findViewById(R.id.change_pass);
        change_courses = findViewById(R.id.chng_courses);
        profilePicture_update = findViewById(R.id.profile_image);



        userName = (TextView) findViewById(R.id.usernameText);
        userName.setText(getText(R.id.registerName));

        fAuth = FirebaseAuth.getInstance();
        fUser = fAuth.getCurrentUser();
        shpref = getSharedPreferences(getString(R.string.preference_file_key), MODE_PRIVATE);

        userName.setText(shpref.getString("username", "Username"));


        del_acc_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder dialog = new AlertDialog.Builder(Account_Settings.this);
                dialog.setTitle("Are you sure?");
                dialog.setMessage("Deleting this account will resultin comploetely removing " +
                        "account from the system and you won't be able to have access to the app.");
                dialog.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        progBar.setVisibility(View.VISIBLE);
                        fUser.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                progBar.setVisibility(View.GONE);
                                if(task.isSuccessful()) {
                                    Toast.makeText(Account_Settings.this,  "Account Deleted",
                                            Toast.LENGTH_LONG).show();
                                    Intent intent = new Intent(Account_Settings.this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                }else{
                                    Toast.makeText(Account_Settings.this,  task.getException().getMessage(),
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                    }
                });
                dialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                    }
                });
                AlertDialog alertDialog = dialog.create();
                alertDialog.show();
            }
        });
        changePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText changeMail = new EditText(view.getContext());
                final AlertDialog.Builder passwordChangeDialog = new AlertDialog.Builder(view.getContext());
                passwordChangeDialog.setTitle("Change Password?");
                passwordChangeDialog.setMessage("Enter your Email to receive Changing Password Link.");
                passwordChangeDialog.setView(changeMail);

                passwordChangeDialog.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String mail = changeMail.getText().toString();
                        fAuth.sendPasswordResetEmail(mail).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Toast.makeText(Account_Settings.this, "Reset link sent to your email!", Toast.LENGTH_SHORT).show();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(Account_Settings.this, "Error! Reset link is not sent."+
                                        e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
                passwordChangeDialog.setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        //close dialog
                    }
                });
                passwordChangeDialog.create().show();
            }
        });

        change_courses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Account_Settings.this, ListViewCheckBox.class));
                Toast.makeText(Account_Settings.this, "Select All Courses You Are Currently Following", Toast.LENGTH_SHORT).show();
            }
        });

        set_location_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Account_Settings.this, MapsActivity.class));
            }
        });
        edit_username_input = findViewById(R.id.userName);
        rootDatabaseRef = FirebaseDatabase.getInstance().getReference().child("users");

        btn_update = (ImageButton) findViewById(R.id.update_username_btn);
        btn_update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = edit_username_input.getText().toString();

                if (name.length() < 5 || name.length() > 16) {
                    edit_username_input.setError("Username is not between 5 and 16 characters");
                    return;
                }

                HashMap map = new HashMap();
                map.put("name", name);

                rootDatabaseRef.child(FirebaseAuth.getInstance().getCurrentUser().getUid()).updateChildren(map).addOnSuccessListener(new OnSuccessListener() {
                    @Override
                    public void onSuccess(Object o) {
                        Toast.makeText(Account_Settings.this, "Username Updated Successfully!", Toast.LENGTH_SHORT).show();
                        edit_username_input.onEditorAction(EditorInfo.IME_ACTION_DONE);
                        edit_username_input.getText().clear();

                        SharedPreferences.Editor editor = shpref.edit();

                        editor.putString("username", name);
                        editor.apply();

                        userName.setText(shpref.getString("username", "Username"));

                    }
                });
            }
        });
    }


}