using UnityEngine;

public class IntroPanelController : MonoBehaviour
{
    public GameObject introPanel;
    public MonoBehaviour playerController;

    void Start()
    {
        introPanel.SetActive(true);

        if (playerController != null)
            playerController.enabled = false;

        Cursor.lockState = CursorLockMode.None;
        Cursor.visible = true;
    }

    public void StartGame()
    {
        introPanel.SetActive(false);

        if (playerController != null)
            playerController.enabled = true;

        Cursor.lockState = CursorLockMode.Locked;
        Cursor.visible = false;
    }
}
