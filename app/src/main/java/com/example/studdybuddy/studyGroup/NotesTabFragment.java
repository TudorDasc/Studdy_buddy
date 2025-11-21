package com.example.studdybuddy.studyGroup;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studdybuddy.Models.UploadedNote;
import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModel;
import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModelFactory;
import com.example.studdybuddy.R;
import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;


/**
 * A simple {@link Fragment} subclass.
 * Use the {@link NotesTabFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class NotesTabFragment extends Fragment {

    // request codes
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int PICK_PDF_FILE = 2;
    private static final int CAMERA_PERMISSION_CODE = 112;
    private static final int STORAGE_PERMISSION_CODE = 113;
    // animations
    private Animation rotateOpen;
    private Animation rotateClose;
    private Animation fromBottom;
    private Animation toBottom;

    // views
    private FloatingActionButton addButton;
    private FloatingActionButton uploadButton;
    private FloatingActionButton cameraButton;
    private ProgressBar progressBar;
    private RecyclerView notesRV;
    private RVNotesAdapter notesAdapter;

    private boolean isClicked;
    private String currentPhotoPath;
    private Uri currentPhotoUri;

    private static final String ARG_GROUP_ID = "groupID";
    private static final String TAG = "NotesTabFragment";
    private StorageReference mStorageRef;



    // TODO: Rename and change types of parameters
    private String mGroupID;
    private StudyGroupViewModel model;

    public NotesTabFragment() {
        // Required empty public constructor
    }


    // TODO: Rename and change types and number of parameters
    public static NotesTabFragment newInstance(String groupId) {
        NotesTabFragment fragment = new NotesTabFragment();
        Bundle args = new Bundle();
        args.putString(ARG_GROUP_ID, groupId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            mGroupID = getArguments().getString(ARG_GROUP_ID);
        }

        model = new ViewModelProvider(requireActivity(), new StudyGroupViewModelFactory(mGroupID)).get(StudyGroupViewModel.class);
        mStorageRef = FirebaseStorage.getInstance().getReference("uploadedNotes/");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_notes_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        isClicked = false;

        // load animations
        rotateOpen = AnimationUtils.loadAnimation(getContext(), R.anim.rotate_open_anim);
        rotateClose = AnimationUtils.loadAnimation(getContext(), R.anim.rotate_close_anim);
        toBottom = AnimationUtils.loadAnimation(getContext(), R.anim.to_bottom_anim);
        fromBottom = AnimationUtils.loadAnimation(getContext(), R.anim.from_bottom_anim);

        addButton = view.findViewById(R.id.addFloatButton);
        uploadButton = view.findViewById(R.id.uploadFloatButton);
        cameraButton = view.findViewById(R.id.cameraFloatButton);
        progressBar = view.findViewById(R.id.uploadProgressBarNotes);
        notesRV = view.findViewById(R.id.notesRV);

        // check for availability of the camera
        if(!getContext().getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            cameraButton.setEnabled(false);
        }

        cameraButton.setOnClickListener(view1 -> {
            checkPermission(Manifest.permission.CAMERA, CAMERA_PERMISSION_CODE);
        });

        uploadButton.setOnClickListener(view1 -> {
            checkPermission(Manifest.permission.READ_EXTERNAL_STORAGE, STORAGE_PERMISSION_CODE);
        });

        addButton.setOnClickListener(view1 -> {
            isClicked = !isClicked;
            NotesTabFragment.this.toggleVisibility();
            NotesTabFragment.this.toggleAnimation();
        });

        model.getCurrentNotesData().observe(getViewLifecycleOwner(), item -> {
            notesAdapter = new RVNotesAdapter(getContext(), item, model);
            notesRV.setAdapter(notesAdapter);
        });
    }


    public void checkPermission(String permission, int reqCode) {

        if(ContextCompat.checkSelfPermission(getContext(), permission) != PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[] {permission}, reqCode);
            return;
        }

        if(reqCode == STORAGE_PERMISSION_CODE) {
            openFile();
            return;
        }

        if(reqCode == CAMERA_PERMISSION_CODE) {
            takePicture();
            return;
        }

        Log.d(TAG, "heloo " + permission + reqCode);

    }



    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode==CAMERA_PERMISSION_CODE) {

            if(grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED){
                Toast.makeText(getContext(), "Camera Permission Granted", Toast.LENGTH_SHORT).show();
                takePicture();
            } else {

                Toast.makeText(getContext(), "Camera Permission Denied", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode==STORAGE_PERMISSION_CODE) {
            if (grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(getContext(), "Storage Permission Granted", Toast.LENGTH_SHORT).show();
                openFile();
            } else {
                Toast.makeText(getContext(), "Storage Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }



    private void openFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");

        // Optionally, specify a URI for the file that should appear in the
        // system file picker when it loads.
//        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, pickerInitialUri);
        Log.d(TAG, "erfsdfsdfsd");

        startActivityForResult(intent, PICK_PDF_FILE);
    }

    private void takePicture() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        // Create the File where the photo should go
        File photoFile = null;
        try {
            photoFile = createImageFile();
        } catch (IOException ex) {
            Log.d(TAG, ex.getStackTrace().toString());
        }

        if (photoFile != null) {
            currentPhotoUri = FileProvider.getUriForFile(getContext(),
                    "com.example.studdybuddy.studyGroup",
                    photoFile);
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri);
            Log.d(TAG, "Starting CAMERA");
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);

        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        Log.d(TAG, requestCode + " " + resultCode);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {

            Log.d(TAG, currentPhotoPath);
            uploadImageFileToFirebase(currentPhotoUri);

        } else if (requestCode == PICK_PDF_FILE) {
            Uri uri = null;
            if (data != null) {
                uri = data.getData();
                Log.d(TAG, "Picked: " + uri);
                uploadDocumentToFirebase(uri);
                // Perform operations on the document using its URI.
            }

        }

    }

    private void uploadImageFileToFirebase(Uri photoUri) {
        StorageMetadata photoMetadata = new StorageMetadata.Builder()
                .setCustomMetadata("author", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .setCustomMetadata("displayName", photoUri.getLastPathSegment())
                .setContentType("image/jpg")
                .build();

        StorageReference noteStorageReference = mStorageRef.child(photoUri.getLastPathSegment());

        // careful with this one
        compressImage(currentPhotoPath);
        uploadFileToFirebase(noteStorageReference, photoUri, photoMetadata);

    }

    private void uploadDocumentToFirebase(Uri fileUri) {
        StorageMetadata fileMetadata = new StorageMetadata.Builder()
                .setCustomMetadata("author", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .setCustomMetadata("displayName", fileUri.getLastPathSegment())
                .setContentType("application/pdf")
                .build();

        StorageReference noteStorageReference = mStorageRef.child(UUID.randomUUID() + fileUri.getLastPathSegment());

        uploadFileToFirebase(noteStorageReference, fileUri, fileMetadata);

    }

    private void uploadFileToFirebase(StorageReference sReference, Uri uri, StorageMetadata metadata) {
        UploadTask uploadTask = sReference
                .putFile(uri, metadata);
        progressBar.setVisibility(View.VISIBLE);
        // prevent user from uploading again
        cameraButton.setEnabled(false);
        uploadButton.setEnabled(false);


        uploadTask.addOnCompleteListener(getActivity(), new OnCompleteListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                Log.d(TAG, "Upload task complete!");
                progressBar.setVisibility(View.GONE);
                cameraButton.setEnabled(true);
                uploadButton.setEnabled(true);
            }
        });

        Task<Uri> urlTask = uploadTask.continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
            @Override
            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                if (!task.isSuccessful()) {
                    throw task.getException();
                }
                Log.d(TAG, "Upload task then fired!");

                // Continue with the task to get the download URL
                return sReference.getDownloadUrl();
            }
        });

        urlTask.addOnCompleteListener(getActivity(), new OnCompleteListener<Uri>() {
            @Override
            public void onComplete(@NonNull Task<Uri> task) {
                if (task.isSuccessful()) {
                    Uri downloadUri = task.getResult();

                    String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                    UploadedNote note = new UploadedNote(downloadUri.toString(), uid,
                            metadata.getCustomMetadata("displayName"), metadata.getContentType(), new Date());

                    model.getDbGroupRef().child("notes").push().setValue(note);
                    Log.d(TAG, "Upload task successful!");


                } else {
                    Log.d(TAG, "ERROR WHILE UPLOADING TO FIREBASE");
                    Toast.makeText(getActivity(), "Error while uploading file!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void compressImage(String photoUri){
        try {
            File file  = new File(photoUri);
            long initialMb = file.length() / 1024;


            // BitmapFactory options to downsize the image
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            o.inSampleSize = 6;
            // factor of downsizing the image

            FileInputStream inputStream = new FileInputStream(file);
            //Bitmap selectedBitmap = null;
            BitmapFactory.decodeStream(inputStream, null, o);
            inputStream.close();

            // The new size we want to scale to
            final int REQUIRED_SIZE=75;

            // Find the correct scale value. It should be the power of 2.
            int scale = 1;
            while(o.outWidth / scale / 2 >= REQUIRED_SIZE &&
                    o.outHeight / scale / 2 >= REQUIRED_SIZE) {
                scale *= 2;
            }

            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = scale;
            inputStream = new FileInputStream(file);

            Bitmap selectedBitmap = BitmapFactory.decodeStream(inputStream, null, o2);
            inputStream.close();

            // here i override the original image file
            file.createNewFile();
            FileOutputStream outputStream = new FileOutputStream(file);

            selectedBitmap.compress(Bitmap.CompressFormat.JPEG, 100 , outputStream);
            long compressedMb =  file.length() / 1024;

            Log.d(TAG, "Image compression successful! From: " + initialMb + "KB to " + compressedMb + " KB");

        } catch (Exception e) {
            Log.d(TAG, e.toString());
        }
    }

    private void uploadImageBytesToFirebase(byte[] data) {
        UploadTask uploadTask = mStorageRef.child("upload_" + UUID.randomUUID()+".jpeg").putBytes(data);
        uploadTask.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d(TAG, e.toString());
            }
        }).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                Log.d(TAG, "Successfully uploaded picture to database");
                Log.d(TAG, taskSnapshot.getMetadata().getContentType());
            }
        });
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        // Save a file: path for use with ACTION_VIEW intents
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }


    private void toggleAnimation() {
        if(isClicked) {
            cameraButton.startAnimation(fromBottom);
            uploadButton.startAnimation(fromBottom);
            addButton.startAnimation(rotateOpen);
            return;
        }

        cameraButton.startAnimation(toBottom);
        uploadButton.startAnimation(toBottom);
        addButton.startAnimation(rotateClose);
    }

    private void toggleVisibility() {
        if(isClicked) {
            uploadButton.setVisibility(View.VISIBLE);
            cameraButton.setVisibility(View.VISIBLE);
            return;
        }

        uploadButton.setVisibility(View.GONE);
        cameraButton.setVisibility(View.GONE);
    }

}

class RVNotesAdapter extends RecyclerView.Adapter<RVNotesAdapter.ViewHolder> {

    private Context context;
    private ArrayList<UploadedNote> notes;
    private StudyGroupViewModel model;

    public RVNotesAdapter(Context context, ArrayList<UploadedNote> notes, StudyGroupViewModel model) {
        this.context = context;
        this.notes = notes;
        this.model = model;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.row_notes_document, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        UploadedNote currentNote = notes.get(position);

        if(currentNote.getFileType().contains(UploadedNote.IMAGE_FILETYPE)) {
            holder.fileIcon.setBackgroundResource(R.drawable.ic_uploaded_image);
        }

        holder.filenameTV.setText(currentNote.getFileName());

        String username = model.getCurrentMembersData().getValue().get(currentNote.getAuthor());
        holder.fileAuthorTV.setText(username);

        holder.itemView.setOnClickListener(view -> {
            Intent viewIntent = new Intent("android.intent.action.VIEW",
                    Uri.parse(currentNote.getUrl()));
            context.startActivity(viewIntent);
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView filenameTV;
        private TextView fileAuthorTV;
        private ImageView fileIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            filenameTV = itemView.findViewById(R.id.fileNameTV);
            fileAuthorTV = itemView.findViewById(R.id.fileAuthorTV);
            fileIcon = itemView.findViewById(R.id.fileIconIV);
        }
    }
}