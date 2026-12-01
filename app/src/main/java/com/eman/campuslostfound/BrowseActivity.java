package com.eman.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BrowseActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private RecyclerView rvItems;
    private TextView tvEmptyState;
    private FloatingActionButton fabAddItem;

    private LostFoundDbHelper dbHelper;
    private ItemAdapter itemAdapter;
    private List<ItemModel> currentItemList;
    private ItemModel selectedContextItem; // Item reference for Context Menu
    private String currentFilterType = "ALL"; // "ALL", "LOST", "FOUND"

    private final String[] CATEGORIES = {
            "Electronics",
            "Cards & IDs",
            "Keys & Badges",
            "Bags & Backpacks",
            "Books & Stationary",
            "Clothing & Accessories",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse);

        dbHelper = new LostFoundDbHelper(this);

        initViews();
        setupNavigationDrawer();
        setupTabLayout();
        setupRecyclerView();
        setupOnBackPressed();
        loadDataFromDatabase();

        fabAddItem.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout);
        rvItems = findViewById(R.id.rv_items);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        fabAddItem = findViewById(R.id.fab_add_item);

        setSupportActionBar(toolbar);
    }

    private void setupNavigationDrawer() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Update drawer header user details
        View headerView = navigationView.getHeaderView(0);
        TextView tvNavName = headerView.findViewById(R.id.tv_nav_name);
        TextView tvNavEmail = headerView.findViewById(R.id.tv_nav_email);

        UserSessionManager sessionManager = new UserSessionManager(this);
        if (tvNavName != null) tvNavName.setText(sessionManager.getUserName());
        if (tvNavEmail != null) tvNavEmail.setText(sessionManager.getUserEmail());
    }

    private void setupTabLayout() {
        tabLayout.addTab(tabLayout.newTab().setText("All Items"));
        tabLayout.addTab(tabLayout.newTab().setText("Lost Items"));
        tabLayout.addTab(tabLayout.newTab().setText("Found Items"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0:
                        currentFilterType = "ALL";
                        break;
                    case 1:
                        currentFilterType = "LOST";
                        break;
                    case 2:
                        currentFilterType = "FOUND";
                        break;
                }
                loadDataFromDatabase();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() {
        rvItems.setLayoutManager(new LinearLayoutManager(this));

        itemAdapter = new ItemAdapter(this, currentItemList, new ItemAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(ItemModel item) {
                showDetailsDialog(item);
            }

            @Override
            public void onItemLongClick(ItemModel item, View view) {
                selectedContextItem = item;
                registerForContextMenu(view);
                openContextMenu(view);
                unregisterForContextMenu(view);
            }

            @Override
            public void onMoreOptionsClick(ItemModel item, View view) {
                showPopupMenu(item, view);
            }
        });

        rvItems.setAdapter(itemAdapter);
    }

    private void loadDataFromDatabase() {
        currentItemList = dbHelper.getItemsByType(currentFilterType);

        if (itemAdapter != null) {
            itemAdapter.updateList(currentItemList);
        }

        if (currentItemList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvItems.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvItems.setVisibility(View.VISIBLE);
        }
    }

    // --- 1. OPTIONS MENU ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add_item) {
            showAddEditDialog(null);
            return true;
        } else if (id == R.id.action_refresh) {
            loadDataFromDatabase();
            Toast.makeText(this, "Data refreshed from Database", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_filter) {
            showCategoryFilterDialog();
            return true;
        } else if (id == R.id.action_toggle_theme) {
            toggleNightMode();
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void toggleNightMode() {
        int currentMode = AppCompatDelegate.getDefaultNightMode();
        if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            Toast.makeText(this, "Switched to Light Theme", Toast.LENGTH_SHORT).show();
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            Toast.makeText(this, "Switched to Dark Theme", Toast.LENGTH_SHORT).show();
        }
    }

    // --- 2. CONTEXT MENU (Long Press) ---
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
        if (selectedContextItem != null) {
            menu.setHeaderTitle(selectedContextItem.getTitle());
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedContextItem == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.ctx_view_details) {
            showDetailsDialog(selectedContextItem);
            return true;
        } else if (id == R.id.ctx_mark_claimed) {
            markItemAsClaimed(selectedContextItem);
            return true;
        } else if (id == R.id.ctx_edit_item) {
            showAddEditDialog(selectedContextItem);
            return true;
        } else if (id == R.id.ctx_delete_item) {
            confirmDeleteItem(selectedContextItem);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    // --- 3. POPUP MENU (3-Dots Button) ---
    private void showPopupMenu(ItemModel item, View anchorView) {
        PopupMenu popup = new PopupMenu(this, anchorView);
        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.pop_view_details) {
                showDetailsDialog(item);
                return true;
            } else if (id == R.id.pop_quick_claim) {
                markItemAsClaimed(item);
                return true;
            } else if (id == R.id.pop_edit_item) {
                showAddEditDialog(item);
                return true;
            } else if (id == R.id.pop_delete_item) {
                confirmDeleteItem(item);
                return true;
            }
            return false;
        });

        popup.show();
    }

    // --- 4. NAVIGATION DRAWER MENU SELECTION ---
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_browse) {
            // Already on browse activity
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        } else if (id == R.id.nav_report_lost) {
            showAddEditDialog(null);
        } else if (id == R.id.nav_report_found) {
            showAddEditDialog(null);
        } else if (id == R.id.nav_my_claims) {
            Toast.makeText(this, "Viewing My Claims", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_campus_map) {
            Toast.makeText(this, "Opening Campus Drop Points", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_logout) {
            UserSessionManager session = new UserSessionManager(this);
            session.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // --- DIALOG HANDLERS ---
    private void showAddEditDialog(ItemModel itemToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit_item, null);
        builder.setView(dialogView);

        TextView tvHeader = dialogView.findViewById(R.id.tv_dialog_header);
        EditText etTitle = dialogView.findViewById(R.id.et_dialog_title);
        RadioGroup rgType = dialogView.findViewById(R.id.rg_dialog_type);
        RadioButton rbLost = dialogView.findViewById(R.id.rb_lost);
        RadioButton rbFound = dialogView.findViewById(R.id.rb_found);
        Spinner spCategory = dialogView.findViewById(R.id.sp_dialog_category);
        EditText etLocation = dialogView.findViewById(R.id.et_dialog_location);
        EditText etEmail = dialogView.findViewById(R.id.et_dialog_email);
        EditText etDescription = dialogView.findViewById(R.id.et_dialog_description);
        Button btnCancel = dialogView.findViewById(R.id.btn_dialog_cancel);
        Button btnSave = dialogView.findViewById(R.id.btn_dialog_save);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        UserSessionManager sessionManager = new UserSessionManager(this);
        etEmail.setText(sessionManager.getUserEmail());

        boolean isEditMode = (itemToEdit != null);
        if (isEditMode) {
            tvHeader.setText("Edit Lost / Found Report");
            etTitle.setText(itemToEdit.getTitle());
            etLocation.setText(itemToEdit.getLocation());
            etEmail.setText(itemToEdit.getContactEmail());
            etDescription.setText(itemToEdit.getDescription());

            if ("LOST".equalsIgnoreCase(itemToEdit.getType())) {
                rbLost.setChecked(true);
            } else {
                rbFound.setChecked(true);
            }

            for (int i = 0; i < CATEGORIES.length; i++) {
                if (CATEGORIES[i].equalsIgnoreCase(itemToEdit.getCategory())) {
                    spCategory.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString();
            String type = rbLost.isChecked() ? "LOST" : "FOUND";

            if (title.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Title and Location are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            String dateToday = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            if (isEditMode) {
                itemToEdit.setTitle(title);
                itemToEdit.setCategory(category);
                itemToEdit.setType(type);
                itemToEdit.setLocation(location);
                itemToEdit.setContactEmail(email);
                itemToEdit.setDescription(description);

                dbHelper.updateItem(itemToEdit);
                Toast.makeText(this, "Report updated in Database!", Toast.LENGTH_SHORT).show();
            } else {
                ItemModel newItem = new ItemModel(title, category, type, location, dateToday, email, description, "Open");
                dbHelper.insertItem(newItem);
                Toast.makeText(this, "New Report saved to SQLite Database!", Toast.LENGTH_SHORT).show();
            }

            dialog.dismiss();
            loadDataFromDatabase();
        });

        dialog.show();
    }

    private void showDetailsDialog(ItemModel item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_item_details, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tv_detail_title);
        TextView tvType = dialogView.findViewById(R.id.tv_detail_type);
        TextView tvCategory = dialogView.findViewById(R.id.tv_detail_category);
        TextView tvLocation = dialogView.findViewById(R.id.tv_detail_location);
        TextView tvDate = dialogView.findViewById(R.id.tv_detail_date);
        TextView tvEmail = dialogView.findViewById(R.id.tv_detail_email);
        TextView tvStatus = dialogView.findViewById(R.id.tv_detail_status);
        TextView tvDescription = dialogView.findViewById(R.id.tv_detail_description);
        Button btnClaim = dialogView.findViewById(R.id.btn_detail_claim);
        Button btnClose = dialogView.findViewById(R.id.btn_detail_close);

        tvTitle.setText(item.getTitle());
        tvType.setText(item.getType());
        tvCategory.setText("Category: " + item.getCategory());
        tvLocation.setText("Location: " + item.getLocation());
        tvDate.setText("Date: " + item.getDate());
        tvEmail.setText("Contact: " + item.getContactEmail());
        tvStatus.setText("Status: " + item.getStatus());
        tvDescription.setText(item.getDescription() != null && !item.getDescription().isEmpty() ? item.getDescription() : "No additional description provided.");

        AlertDialog dialog = builder.create();

        btnClaim.setOnClickListener(v -> {
            markItemAsClaimed(item);
            dialog.dismiss();
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void markItemAsClaimed(ItemModel item) {
        dbHelper.updateItemStatus(item.getId(), "Claimed");
        Toast.makeText(this, "Item mark as Claimed/Resolved!", Toast.LENGTH_SHORT).show();
        loadDataFromDatabase();
    }

    private void confirmDeleteItem(ItemModel item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Report")
                .setMessage("Are you sure you want to delete '" + item.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteItem(item.getId());
                    Toast.makeText(this, "Item deleted from SQLite DB", Toast.LENGTH_SHORT).show();
                    loadDataFromDatabase();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCategoryFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Filter by Category");
        builder.setItems(CATEGORIES, (dialog, which) -> {
            String selectedCat = CATEGORIES[which];
            Toast.makeText(this, "Filtered by " + selectedCat, Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Campus Lost & Found")
                .setMessage("Campus Lost & Found v2.0\n\nFeatures:\n• SQLite Database Integration\n• Custom RecyclerView Adapter\n• Tab Navigation\n• Navigation Drawer\n• Options, Context & Popup Menus")
                .setPositiveButton("OK", null)
                .show();
    }

    private void setupOnBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }
}