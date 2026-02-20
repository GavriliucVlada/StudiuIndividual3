package md.ceiti.retailmusic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ViolinView extends InstrumentView<InstrumentView.InstrumentItem> {

    @Override
    protected void loadItemsFromDB() {
        String sql = "SELECT p.product_id, p.title, p.description, p.price, pi.image_path " +
                "FROM products p " +
                "LEFT JOIN product_images pi ON p.product_id = pi.product_id " +
                "WHERE p.subcategory_id = (SELECT subcategory_id FROM subcategories WHERE name='VIOLINS') " +
                "ORDER BY p.product_id, pi.position";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int currentProductId = -1;
            InstrumentItem currentItem = null;
            List<String> images = null;

            while (rs.next()) {
                int productId = rs.getInt("product_id");
                String title = rs.getString("title");
                String description = rs.getString("description");
                String price = rs.getString("price");
                String imagePath = rs.getString("image_path");

                if (productId != currentProductId) {
                    if (currentItem != null) items.add(currentItem);
                    images = new ArrayList<>();
                    currentItem = new InstrumentItem(productId, title, description, price, images);
                    currentProductId = productId;
                }
                images.add(imagePath);
            }
            if (currentItem != null) items.add(currentItem);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
