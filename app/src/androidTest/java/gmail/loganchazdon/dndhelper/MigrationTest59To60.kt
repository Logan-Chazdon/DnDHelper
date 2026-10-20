package gmail.loganchazdon.dndhelper

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import model.database.RoomDataBase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class MigrationTest59To60 {
    private val TEST_DB = "migration-test-59-60"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        RoomDataBase::class.java
    )
    private lateinit var db: SupportSQLiteDatabase

    @Test
    fun migration() {
        db = helper.createDatabase(TEST_DB, 59).apply {
            execSQL("INSERT INTO `main`.`characters` (`name`, `personalityTraits`, `ideals`, `bonds`, `flaws`, `notes`, `currentHp`, `tempHp`, `conditions`, `resistances`, `id`, `statGenerationMethodIndex`, `baseStats`, `backpack`, `inspiration`, `positiveDeathSaves`, `negativeDeathSaves`, `spellSlots`, `addedLanguages`, `addedProficiencies`) VALUES ('My Character', '', '', '', '', '', 0, 0, '[]', '[]', 1, 0, '{}', '{\"addedCurrency\":{\"pp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Platinum pieces\",\"type\":\"Currency\",\"weight\":0},\"gp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Gold pieces\",\"type\":\"Currency\",\"weight\":0},\"ep\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Electrum pieces\",\"type\":\"Currency\",\"weight\":0},\"sp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Silver pieces\",\"type\":\"Currency\",\"weight\":0},\"cp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Copper pieces\",\"type\":\"Currency\",\"weight\":0}},\"addedItems\":[],\"backgroundCurrency\":{\"pp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Platinum pieces\",\"type\":\"Currency\",\"weight\":0},\"gp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Gold pieces\",\"type\":\"Currency\",\"weight\":0},\"ep\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Electrum pieces\",\"type\":\"Currency\",\"weight\":0},\"sp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Silver pieces\",\"type\":\"Currency\",\"weight\":0},\"cp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Copper pieces\",\"type\":\"Currency\",\"weight\":0}},\"backgroundItems\":[],\"classCurrency\":{\"pp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Platinum pieces\",\"type\":\"Currency\",\"weight\":0},\"gp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Gold pieces\",\"type\":\"Currency\",\"weight\":0},\"ep\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Electrum pieces\",\"type\":\"Currency\",\"weight\":0},\"sp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Silver pieces\",\"type\":\"Currency\",\"weight\":0},\"cp\":{\"amount\":0,\"maxInfusions\":0,\"name\":\"Copper pieces\",\"type\":\"Currency\",\"weight\":0}},\"classItems\":[],\"equippedArmor\":{\"baseAc\":10,\"dexCap\":5,\"index\":\"none\",\"infusions\":[],\"maxInfusions\":1,\"name\":\"none\",\"stealth\":\"-\",\"type\":\"Armor\"}}', 0, 0, 0, '[]', '[]', '[]');\n")
            close()
        }


        db = helper.runMigrationsAndValidate(TEST_DB, 60, true)



        assert(db.version == 60)
        assert(db.isDatabaseIntegrityOk)

        val cursor = db.query("SELECT * FROM characters", arrayOf())
        assert(cursor.count == 1)
    }
}