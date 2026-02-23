using TMPro;
using UnityEngine;

public class AnimalInteraction : MonoBehaviour
{
    [Header("UI")]
    public GameObject interactionPanel;
    public TextMeshProUGUI interactionText;

    [Header("Quiz")]
    public QuizManager quizManager;

    private bool playerInRange = false;
    private QuizAnimal quizAnimal;

    void Start()
    {
        quizAnimal = GetComponent<QuizAnimal>();

        if (interactionPanel != null)
            interactionPanel.SetActive(false);

    }

    void OnTriggerEnter(Collider other)
    {
        if (!other.CompareTag("Player")) return;

        playerInRange = true;

        if (interactionText != null && quizAnimal != null)
            interactionText.text = $"Apasă E pentru a salva {quizAnimal.animalName}";

        if (interactionPanel != null)
            interactionPanel.SetActive(true);
    }

    void OnTriggerExit(Collider other)
    {
        if (!other.CompareTag("Player")) return;

        playerInRange = false;

        if (interactionPanel != null)
            interactionPanel.SetActive(false);
    }

    void Update()
    {
        if (!playerInRange) return;

        if (Input.GetKeyDown(KeyCode.E))
        {
            playerInRange = false;

            if (interactionPanel != null)
                interactionPanel.SetActive(false);

            if (quizManager != null && quizAnimal != null)
                quizManager.OpenQuiz(quizAnimal);
        }
    }
}
