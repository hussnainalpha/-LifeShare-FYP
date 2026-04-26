package com.example.lifeshare

import FAQAdapter
import android.content.Intent
import android.media.Image
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.dataclass.FAQItem

class FAQActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faq)


        val btnback = findViewById<ImageView>(R.id.back_btn)

        btnback.setOnClickListener{

            intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }



        // Inside your FAQActivity, after setContentView(R.layout.activity_faq)
        val faqList = listOf(
            FAQItem("Q: Who can donate blood?", "A: Most healthy adults can donate blood. Age, weight, and health conditions may have specific criteria."),
            FAQItem("Q: How often can one donate blood?", "A: Typically, donors can give blood every 8 to 12 weeks, but this may vary based on local regulations."),
            FAQItem("Q: Is it safe to donate blood?", "A: Yes, blood donation is safe. Strict screening measures are in place to ensure the safety of both donors and recipients."),
            FAQItem("Q: Are there any side effects of blood donation?", "A: Minor side effects like dizziness or fatigue may occur, but they are usually temporary. Serious complications are extremely rare."),

            FAQItem("Q: Can I donate organs while I am alive?", "A: Yes, certain organs, like kidneys, can be donated by living individuals."),
            FAQItem("Q: Can I choose which organs to donate?", "A: Yes, in most cases, donors can specify which organs or tissues they are willing to donate."),
            FAQItem("Q: How are organs allocated to recipients?", "A: Organ allocation is typically based on factors like medical urgency, compatibility, and waiting time."),
            FAQItem("Q: Can family members override my decision to donate organs after my death?", "A: It's crucial to communicate your wishes with family members. In some cases, legal documents may help ensure your decision is honored."),
            FAQItem("Q: Are there religious or cultural considerations for organ donation?", "A: Some religions and cultures may have specific views on organ donation. It's advisable to consult with religious or cultural leaders."),
            FAQItem("Q: Can organs be donated after death due to infectious diseases?", "A: Depending on the disease, some organs may still be eligible for donation. It varies, and medical professionals will assess the suitability."),
            FAQItem("Q: How long can organs be preserved before transplantation?", "A: Preservation times vary for different organs but are generally limited. The faster a transplant can occur, the better the chances of success."),
            FAQItem("Q: Are there financial costs associated with organ donation?", "A: Organ donation is typically a gift, and the recipient's insurance or other funding sources cover medical costs. However, the donor's medical expenses are usually covered."),

            FAQItem("Q: What types of medical equipment can be donated?", "A: Various medical equipment, including hospital beds, wheelchairs, and diagnostic tools, can be donated."),
            FAQItem("Q: How can I donate medical equipment?", "A: Reach out to local healthcare facilities, charities, or organizations that accept medical equipment donations."),
            FAQItem("Q: Can individuals donate new medical equipment?", "A: Yes, many organizations accept donations of new medical equipment. Contact local healthcare providers or charities to inquire about their needs."),
            FAQItem("Q: Is there a tax benefit for donating medical equipment?", "A: Depending on the country and local laws, there may be tax benefits for donating medical equipment. Consult with tax professionals for advice."),
            FAQItem("Q: Are there specific regulations for donating used medical equipment?", "A: Yes, used medical equipment donations may be subject to certain regulations. It's essential to comply with local health and safety standards."),
            FAQItem("Q: Can businesses or medical facilities donate surplus medical equipment?", "A: Yes, many organizations welcome donations from businesses and medical facilities. Coordination with the receiving organization is key."),

            FAQItem("Q: Can I donate over-the-counter medications?", "A: Depending on the organization, some accept over-the-counter medications. Check with local pharmacies or charitable institutions for guidelines."),
            FAQItem("Q: What precautions should I take when donating prescription medications?", "A: Ensure that the medications are unopened, within their expiration date, and comply with local regulations. Prescription medication donations may have specific requirements."),
            FAQItem("Q: Can I donate medications from another country?", "A: Regulations vary, and it's essential to check with local authorities. In some cases, international donations may not be accepted."),
            FAQItem("Q: How are donated medicines distributed to those in need?", "A: Medicines are typically distributed through established healthcare channels, charities, or organizations working in collaboration with healthcare providers."),
            FAQItem("Q: Can I donate medical supplies along with medicines?", "A: Yes, many donation programs accept a combination of medical supplies and medicines. Confirm the specific requirements with the receiving organization.")
        )
        val recyclerView: RecyclerView = findViewById(R.id.recyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = FAQAdapter(faqList)

    }
}
