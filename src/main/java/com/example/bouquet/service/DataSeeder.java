package com.example.bouquet.service;

import com.example.bouquet.entity.Bouquet;
import com.example.bouquet.entity.Flower;
import com.example.bouquet.entity.User;
import com.example.bouquet.entity.Wrapping;
import com.example.bouquet.repository.BouquetRepository;
import com.example.bouquet.repository.FlowerRepository;
import com.example.bouquet.repository.UserRepository;
import com.example.bouquet.repository.WrappingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 首次启动时写入演示数据：账号、花材、包装袋与示例花束。
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final FlowerRepository flowerRepository;
    private final WrappingRepository wrappingRepository;
    private final BouquetRepository bouquetRepository;
    private final UserService userService;
    private final BouquetService bouquetService;
    private final OrderService orderService;
    private final CardCatalog cardCatalog;

    public DataSeeder(UserRepository userRepository, FlowerRepository flowerRepository,
                      WrappingRepository wrappingRepository, BouquetRepository bouquetRepository,
                      UserService userService, BouquetService bouquetService, OrderService orderService,
                      CardCatalog cardCatalog) {
        this.userRepository = userRepository;
        this.flowerRepository = flowerRepository;
        this.wrappingRepository = wrappingRepository;
        this.bouquetRepository = bouquetRepository;
        this.userService = userService;
        this.bouquetService = bouquetService;
        this.orderService = orderService;
        this.cardCatalog = cardCatalog;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedFlowers();
        seedWrappings();
        seedBouquets();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(userService.encode("admin", "admin123"));
        admin.setRealName("花店主理人");
        admin.setPhone("13900001111");
        admin.setAddress("花语工坊旗舰店");
        admin.setRole(User.ROLE_ADMIN);
        userRepository.save(admin);

        User customer = new User();
        customer.setUsername("user");
        customer.setPassword(userService.encode("user", "user123"));
        customer.setRealName("张小雨");
        customer.setPhone("13800138000");
        customer.setAddress("上海市徐汇区漕溪北路 100 号 3 号楼 502");
        customer.setRole(User.ROLE_CUSTOMER);
        userRepository.save(customer);

        log.info("已初始化演示账号：admin/admin123（管理员）、user/user123（顾客）");
    }

    private void seedFlowers() {
        if (flowerRepository.count() > 0) {
            return;
        }
        flower("红玫瑰", "玫瑰", "正红", "热烈而真挚的爱", "12.00", 200, "rose-red",
                "经典红玫瑰，花型饱满，适合表白与纪念日。");
        flower("粉玫瑰", "玫瑰", "粉色", "初恋与温柔的告白", "11.00", 180, "rose-pink",
                "柔和的粉玫瑰，气质甜美，送朋友与恋人都合适。");
        flower("白玫瑰", "玫瑰", "纯白", "纯洁与尊敬", "12.00", 160, "rose-white",
                "白玫瑰干净素雅，常用于婚礼与正式场合。");
        flower("香槟玫瑰", "玫瑰", "香槟", "只钟情于你", "13.00", 150, "rose-champagne",
                "香槟色高级耐看，是最受欢迎的玫瑰之一。");
        flower("碎冰蓝玫瑰", "玫瑰", "冰蓝", "奇迹与相遇", "16.00", 90, "rose-blue",
                "染色碎冰蓝玫瑰，冷调高级，适合个性搭配。");
        flower("永生玫瑰", "玫瑰", "复古红", "永不凋零的爱", "25.00", 60, "preserved-rose",
                "经特殊工艺处理的永生花，可长期保存。");
        flower("橙色郁金香", "郁金香", "橘橙", "温暖与热爱", "9.00", 140, "tulip-orange",
                "明快的橙色郁金香，春日氛围感十足。");
        flower("香槟郁金香", "郁金香", "香槟", "优雅的祝福", "9.00", 140, "tulip-champagne",
                "花苞挺立，色调柔和，适合简约风格。");
        flower("粉百合", "百合", "粉色", "百年好合", "10.00", 120, "lily-pink",
                "带香气的粉百合，花头大，适合做主花。");
        flower("白百合", "百合", "白色", "纯洁与庄严", "10.00", 120, "lily-white",
                "经典白百合，清新雅致。");
        flower("红康乃馨", "康乃馨", "红色", "感恩与母爱", "7.00", 200, "carnation-red",
                "母亲节与教师节的热门花材。");
        flower("粉康乃馨", "康乃馨", "粉色", "温柔的祝福", "7.00", 200, "carnation-pink",
                "粉色康乃馨层次丰富，性价比高。");
        flower("向日葵", "向日葵", "明黄", "向阳而生", "8.00", 100, "sunflower-yellow",
                "花朵大而明亮，给人满满元气。");
        flower("蓝绣球", "绣球", "雾蓝", "团圆与美满", "15.00", 80, "hydrangea-blue",
                "花球饱满，单支就能撑起整个造型。");
        flower("粉绣球", "绣球", "浅粉", "浪漫的期许", "15.00", 80, "hydrangea-pink",
                "柔粉绣球，浪漫氛围感担当。");
        flower("紫洋桔梗", "洋桔梗", "紫色", "真诚不变的爱", "9.00", 150, "eustoma-purple",
                "花瓣层层叠叠，比玫瑰更显温柔。");
        flower("满天星", "配花", "纯白", "守望与思念", "5.00", 300, "gypsophila-white",
                "百搭配花，能明显增加花束的蓬松度。");
        flower("尤加利叶", "叶材", "灰绿", "治愈与守护", "6.00", 250, "eucalyptus-green",
                "带独特清香的叶材，是韩式花束的标配。");

        log.info("已初始化 {} 种花材", flowerRepository.count());
    }

    private void flower(String name, String category, String color, String meaning, String price,
                        int stock, String imageBase, String description) {
        Flower flower = new Flower();
        flower.setName(name);
        flower.setCategory(category);
        flower.setColor(color);
        flower.setMeaning(meaning);
        flower.setPrice(new BigDecimal(price));
        flower.setStock(stock);
        flower.setImageUrl("/images/flowers/" + imageBase + ".jpg");
        flower.setCloseImageUrl("/images/flowers/" + imageBase + "-close.jpg");
        flower.setDescription(description);
        flower.setActive(true);
        flowerRepository.save(flower);
    }

    private void seedWrappings() {
        if (wrappingRepository.count() > 0) {
            return;
        }
        wrapping("经典牛皮纸袋", "牛皮纸", "原木色", "#E3C6A0", "#C9A87C", "#8B5E3C",
                "18.00", "质朴自然的牛皮纸，适合田园风与森系花束。");
        wrapping("雾面柔光纸", "雾面纸", "雾霾蓝", "#CBD5E1", "#9FB0C6", "#64748B",
                "20.00", "雾面质感自带柔光，冷色调搭配更高级。");
        wrapping("韩式白纱网", "网纱", "米白", "#F5F1EA", "#E4DACB", "#D9B8A6",
                "25.00", "轻盈的白色网纱，营造韩剧同款氛围。");
        wrapping("樱花粉手提袋", "手提袋", "浅粉", "#F8D7DC", "#EFB9C3", "#C98A9A",
                "22.00", "少女感满满的粉色手提袋，送礼更方便。");
        wrapping("复古报纸袋", "报纸纸", "米黄", "#EFE6D2", "#D8C9AC", "#7A6A52",
                "19.00", "复古英文报纸纹理，文艺气息十足。");
        wrapping("墨绿丝绒礼盒", "礼盒", "墨绿", "#2F4F43", "#1E3A31", "#C8B27F",
                "35.00", "丝绒质感礼盒，适合纪念日等重要场合。");
        wrapping("香槟金缎面袋", "缎面", "香槟金", "#E8D3A9", "#D2B77E", "#9C7B45",
                "28.00", "缎面光泽柔和，整体气质优雅。");
        wrapping("透明果冻手提袋", "手提袋", "透明", "#EAF2F5", "#C8DCE3", "#E7A0B0",
                "23.00", "透明果冻袋可完整展示花束，年轻感强。");
        wrapping("落日橘格纹袋", "格纹纸", "落日橘", "#F3B27A", "#DE8F52", "#B4573A",
                "21.00", "温暖橘色格纹，适合向日葵等暖色花材。");
        wrapping("勃艮第酒红袋", "雾面纸", "酒红", "#7B2D3B", "#5E1F2B", "#D4AF7A",
                "26.00", "酒红配金色丝带，浪漫又浓烈。");

        log.info("已初始化 {} 款包装袋", wrappingRepository.count());
    }

    private void wrapping(String name, String style, String color, String wrapColor,
                          String accentColor, String ribbonColor, String price, String description) {
        Wrapping wrapping = new Wrapping();
        wrapping.setName(name);
        wrapping.setStyle(style);
        wrapping.setColor(color);
        wrapping.setWrapColor(wrapColor);
        wrapping.setAccentColor(accentColor);
        wrapping.setRibbonColor(ribbonColor);
        wrapping.setPrice(new BigDecimal(price));
        wrapping.setDescription(description);
        wrapping.setActive(true);
        wrappingRepository.save(wrapping);
    }

    private void seedBouquets() {
        if (bouquetRepository.count() > 0 || flowerRepository.count() == 0) {
            return;
        }
        User customer = userRepository.findByUsername("user").orElse(null);
        if (customer == null) {
            return;
        }
        List<Flower> flowers = flowerRepository.findByActiveTrueOrderByCategoryAscIdAsc();
        List<Wrapping> wrappings = wrappingRepository.findAllByOrderByIdAsc();
        if (flowers.size() < 5 || wrappings.size() < 3) {
            return;
        }
        try {
            Bouquet first = bouquetService.save(customer.getId(), null, "温柔告白", "送给喜欢的人，希望她喜欢",
                    null, wrappings.get(0), cardCatalog.find("romantic"),
                    List.of(new BouquetItemForm(flowerId(flowers, "红玫瑰"), 6),
                            new BouquetItemForm(flowerId(flowers, "满天星"), 8),
                            new BouquetItemForm(flowerId(flowers, "尤加利叶"), 3)));
            bouquetService.save(customer.getId(), null, "元气夏日", "生日惊喜",
                    null, wrappings.get(8), cardCatalog.find("kraft"),
                    List.of(new BouquetItemForm(flowerId(flowers, "向日葵"), 3),
                            new BouquetItemForm(flowerId(flowers, "橙色郁金香"), 5)));
            orderService.createFromBouquet(customer.getId(), first.getId(), "张小雨", "13800138000",
                    "上海市徐汇区漕溪北路 100 号 3 号楼 502", "请用顺丰发货，谢谢", false);
            log.info("已初始化示例花束与示例订单");
        } catch (RuntimeException e) {
            log.warn("初始化示例花束失败：{}", e.getMessage());
        }
    }

    private Long flowerId(List<Flower> flowers, String name) {
        return flowers.stream()
                .filter(f -> name.equals(f.getName()))
                .map(Flower::getId)
                .findFirst()
                .orElse(flowers.get(0).getId());
    }
}
